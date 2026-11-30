package br.edu.ifpb.es.pweb3.service;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.es.pweb3.dto.LoginRequest;
import br.edu.ifpb.es.pweb3.dto.TokenResponse;
import br.edu.ifpb.es.pweb3.model.Usuario;
import br.edu.ifpb.es.pweb3.repository.UsuarioRepository;

@Service
public class AutenticacaoService {

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder encoder;
    private final UsuarioRepository usuarios;
    private final String issuer;
    private final String audience;
    private final long expiracao;

    public AutenticacaoService(
        AuthenticationManager authenticationManager,
        JwtEncoder encoder,
        UsuarioRepository usuarios,
        @Value("${app.jwt.issuer}") String issuer,
        @Value("${app.jwt.audience}") String audience,
        @Value("${app.jwt.expiration-seconds}") long expiracao
    ) {
        this.authenticationManager = authenticationManager;
        this.encoder = encoder;
        this.usuarios = usuarios;
        this.issuer = issuer;
        this.audience = audience;
        this.expiracao = expiracao;
    }

    @Transactional(readOnly = true)
    public TokenResponse autenticar(LoginRequest request) {
        Authentication autenticacao = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.login(), request.senha())
        );

        Usuario usuario = usuarios.findByLogin(autenticacao.getName())
            .orElseThrow(() -> new IllegalStateException(
                "O usuário autenticado não foi encontrado no banco de dados."
            ));

        Instant agora = Instant.now();
        Instant expiraEm = agora.plusSeconds(expiracao);

        List<String> perfis = usuario.getPerfis()
            .stream()
            .map(Enum::name)
            .sorted()
            .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(issuer)
            .audience(List.of(audience))
            .subject(usuario.getId().toString())
            .issuedAt(agora)
            .expiresAt(expiraEm)
            .claim("login", usuario.getLogin())
            .claim("perfis", perfis)
            .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
            .type("JWT")
            .build();

        String token = encoder.encode(
            JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        return new TokenResponse(token, "Bearer", expiracao);
    }
}
