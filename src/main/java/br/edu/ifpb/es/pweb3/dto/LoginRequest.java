package br.edu.ifpb.es.pweb3.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank(message = "O login é obrigatório.")
    @Size(max = 50, message = "O login deve possuir no máximo 50 caracteres.")
    String login,

    @NotBlank(message = "A senha é obrigatória.")
    @Size(max = 72, message = "A senha deve possuir no máximo 72 caracteres.")
    String senha
) {
}
