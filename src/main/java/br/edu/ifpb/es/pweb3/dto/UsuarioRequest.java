package br.edu.ifpb.es.pweb3.dto;

import java.util.Set;

import br.edu.ifpb.es.pweb3.model.enums.PerfilUsuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
    @NotBlank(message = "O login é obrigatório.")
    @Size(min = 3, max = 50, message = "O login deve possuir entre 3 e 50 caracteres.")
    String login,

    @NotBlank(message = "A senha é obrigatória.")
    @Size(min = 8, max = 72, message = "A senha deve possuir entre 8 e 72 caracteres.")
    String senha,

    @NotEmpty(message = "Informe pelo menos um perfil para o usuário.")
    Set<PerfilUsuario> perfis
) {
}
