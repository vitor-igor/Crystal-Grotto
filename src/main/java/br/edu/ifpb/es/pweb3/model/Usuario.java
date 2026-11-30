package br.edu.ifpb.es.pweb3.model;

import java.util.HashSet;
import java.util.Set;

import br.edu.ifpb.es.pweb3.model.enums.PerfilUsuario;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_usuario")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long id;

    @Column(name = "login", nullable = false, unique = true, length = 50)
    private String login;

    // Armazena somente o hash BCrypt, nunca a senha em texto puro.
    @Column(name = "senha_hash", nullable = false, length = 100)
    private String senhaHash;

    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "tb_usuario_perfil",
        joinColumns = @JoinColumn(name = "id_usuario")
    )
    @Column(name = "perfil", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private Set<PerfilUsuario> perfis = new HashSet<>();
}
