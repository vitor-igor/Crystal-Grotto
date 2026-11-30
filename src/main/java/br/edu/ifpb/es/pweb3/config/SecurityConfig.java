package br.edu.ifpb.es.pweb3.config;

import java.util.Base64;
import java.util.Objects;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

import br.edu.ifpb.es.pweb3.security.JwtUsuarioConverter;
import br.edu.ifpb.es.pweb3.security.SegurancaResponseHandler;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
        AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecretKey jwtSecretKey(
        @Value("${app.jwt.secret}") String segredoBase64
    ) {
        final byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(segredoBase64);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                "JWT_SECRET deve ser uma chave válida codificada em Base64.",
                exception
            );
        }

        if (bytes.length < 32) {
            throw new IllegalArgumentException(
                "JWT_SECRET deve representar pelo menos 32 bytes aleatórios após decodificação Base64."
            );
        }

        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        OctetSequenceKey chave = new OctetSequenceKey.Builder(jwtSecretKey)
            .algorithm(JWSAlgorithm.HS256)
            .keyID("crystal-grotto-hs256")
            .build();

        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(
            new JWKSet(chave)
        );

        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean
    public JwtDecoder jwtDecoder(
        SecretKey jwtSecretKey,
        @Value("${app.jwt.issuer}") String issuer,
        @Value("${app.jwt.audience}") String audience
    ) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder
            .withSecretKey(jwtSecretKey)
            .macAlgorithm(MacAlgorithm.HS256)
            .build();

        OAuth2TokenValidator<Jwt> validacaoIssuerETempo =
            JwtValidators.createDefaultWithIssuer(issuer);

        OAuth2TokenValidator<Jwt> validacaoAudience = jwt ->
            jwt.getAudience() != null && jwt.getAudience().contains(audience)
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "Audiência do token inválida.", null)
                );

        OAuth2TokenValidator<Jwt> validacaoExpiracaoObrigatoria = jwt ->
            Objects.nonNull(jwt.getExpiresAt())
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "Token sem prazo de expiração.", null)
                );

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
            validacaoIssuerETempo,
            validacaoAudience,
            validacaoExpiracaoObrigatoria
        ));

        return decoder;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        SegurancaResponseHandler responseHandler,
        JwtUsuarioConverter jwtUsuarioConverter
    ) throws Exception {
        return http
            .csrf(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs",
                    "/v3/api-docs/**"
                ).permitAll()

                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()

                .requestMatchers(HttpMethod.GET,
                    "/api/cavernas", "/api/cavernas/**",
                    "/api/expedicoes", "/api/expedicoes/**"
                ).hasAnyRole("CONSULTA", "PESQUISADOR", "ADMINISTRADOR")

                .requestMatchers(HttpMethod.POST,
                    "/api/cavernas", "/api/expedicoes"
                ).hasAnyRole("PESQUISADOR", "ADMINISTRADOR")

                .requestMatchers(HttpMethod.PUT,
                    "/api/cavernas/**", "/api/expedicoes/**"
                ).hasAnyRole("PESQUISADOR", "ADMINISTRADOR")

                .requestMatchers(HttpMethod.DELETE,
                    "/api/cavernas/**", "/api/expedicoes/**"
                ).hasAnyRole("PESQUISADOR", "ADMINISTRADOR")

                .requestMatchers("/api/usuarios", "/api/usuarios/**")
                    .hasRole("ADMINISTRADOR")

                .anyRequest().denyAll()
            )
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(responseHandler)
                .accessDeniedHandler(responseHandler)
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .authenticationEntryPoint(responseHandler)
                .accessDeniedHandler(responseHandler)
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtUsuarioConverter))
            )
            .build();
    }
}
