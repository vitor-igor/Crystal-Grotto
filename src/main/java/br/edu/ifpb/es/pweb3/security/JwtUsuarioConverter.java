package br.edu.ifpb.es.pweb3.security;

import java.util.List;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import br.edu.ifpb.es.pweb3.model.Usuario;
import br.edu.ifpb.es.pweb3.repository.UsuarioRepository;

@Component
public class JwtUsuarioConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UsuarioRepository repository;

    public JwtUsuarioConverter(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        try {
            Long idUsuario = Long.valueOf(jwt.getSubject());

            Usuario usuario = repository.findById(idUsuario)
                .orElseThrow(this::tokenInvalido);

            if (!usuario.isAtivo()) {
                throw tokenInvalido();
            }

            List<SimpleGrantedAuthority> autoridades = usuario.getPerfis()
                .stream()
                .map(perfil -> new SimpleGrantedAuthority("ROLE_" + perfil.name()))
                .toList();

            return new JwtAuthenticationToken(jwt, autoridades, usuario.getLogin());
        } catch (NumberFormatException exception) {
            throw tokenInvalido();
        }
    }

    private OAuth2AuthenticationException tokenInvalido() {
        return new OAuth2AuthenticationException(
            new OAuth2Error("invalid_token", "Token inválido.", null)
        );
    }
}
