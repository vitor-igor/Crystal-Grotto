package br.edu.ifpb.es.pweb3.dto;

import java.util.Set;

import br.edu.ifpb.es.pweb3.model.Usuario;
import br.edu.ifpb.es.pweb3.model.enums.PerfilUsuario;

public record UsuarioResponse(
    Long id,
    String login,
    boolean ativo,
    Set<PerfilUsuario> perfis
) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
            usuario.getId(),
            usuario.getLogin(),
            usuario.isAtivo(),
            Set.copyOf(usuario.getPerfis())
        );
    }
}
