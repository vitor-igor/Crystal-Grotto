package br.edu.ifpb.es.pweb3.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import br.edu.ifpb.es.pweb3.model.Usuario;
import br.edu.ifpb.es.pweb3.model.enums.PerfilUsuario;
import br.edu.ifpb.es.pweb3.repository.UsuarioRepository;

@Component
@ConditionalOnProperty(
    prefix = "app.bootstrap-admin",
    name = "enabled",
    havingValue = "true"
)
public class AdministradorInicializador implements ApplicationRunner {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String login;
    private final String senha;

    public AdministradorInicializador(
        UsuarioRepository repository,
        PasswordEncoder passwordEncoder,
        @Value("${app.bootstrap-admin.login}") String login,
        @Value("${app.bootstrap-admin.password}") String senha
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.login = login;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (login == null || login.isBlank() || senha == null || senha.isBlank()) {
            throw new IllegalStateException(
                "APP_BOOTSTRAP_ADMIN_LOGIN e APP_BOOTSTRAP_ADMIN_PASSWORD devem ser configurados "
                + "quando APP_BOOTSTRAP_ADMIN_ENABLED=true."
            );
        }

        String loginNormalizado = login.trim().toLowerCase(java.util.Locale.ROOT);

        Usuario administrador = repository.findByLogin(loginNormalizado)
            .orElseGet(() -> {
                Usuario novo = new Usuario();
                novo.setLogin(loginNormalizado);
                novo.setSenhaHash(passwordEncoder.encode(senha));
                novo.setAtivo(true);
                return novo;
            });

        administrador.getPerfis().add(PerfilUsuario.ADMINISTRADOR);
        repository.save(administrador);
    }
}
