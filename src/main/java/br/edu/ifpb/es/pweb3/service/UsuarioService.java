package br.edu.ifpb.es.pweb3.service;

import java.util.HashSet;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.es.pweb3.dto.UsuarioRequest;
import br.edu.ifpb.es.pweb3.dto.UsuarioResponse;
import br.edu.ifpb.es.pweb3.exception.RecursoDuplicadoException;
import br.edu.ifpb.es.pweb3.model.Usuario;
import br.edu.ifpb.es.pweb3.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
        UsuarioRepository repository,
        PasswordEncoder passwordEncoder
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponse criar(UsuarioRequest request) {
        String login = request.login().trim().toLowerCase(Locale.ROOT);

        if (repository.existsByLogin(login)) {
            throw new RecursoDuplicadoException(
                "Já existe um usuário com o login: " + login
            );
        }

        Usuario usuario = new Usuario();
        usuario.setLogin(login);
        usuario.setSenhaHash(passwordEncoder.encode(request.senha()));
        usuario.setAtivo(true);
        usuario.setPerfis(new HashSet<>(request.perfis()));

        return UsuarioResponse.from(repository.save(usuario));
    }
}
