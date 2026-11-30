package br.edu.ifpb.es.pweb3.service;

import java.util.Locale;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.es.pweb3.model.Usuario;
import br.edu.ifpb.es.pweb3.repository.UsuarioRepository;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository repository;

    public UsuarioDetailsService(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        String loginNormalizado = login.trim().toLowerCase(Locale.ROOT);
        Usuario usuario = repository.findByLogin(loginNormalizado)
            .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));

        String[] perfis = usuario.getPerfis()
            .stream()
            .map(Enum::name)
            .toArray(String[]::new);

        return User.withUsername(usuario.getLogin())
            .password(usuario.getSenhaHash())
            .roles(perfis)
            .disabled(!usuario.isAtivo())
            .build();
    }
}
