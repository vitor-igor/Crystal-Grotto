package br.edu.ifpb.es.pweb3.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import br.edu.ifpb.es.pweb3.dto.UsuarioRequest;
import br.edu.ifpb.es.pweb3.dto.UsuarioResponse;
import br.edu.ifpb.es.pweb3.service.UsuarioService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuários", description = "Gerenciamento administrativo de usuários e perfis")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(
        summary = "Cadastrar usuário",
        description = "Cria um usuário e associa seus perfis. Operação exclusiva de ADMINISTRADOR."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuário cadastrado."),
        @ApiResponse(responseCode = "400", description = "Dados inválidos."),
        @ApiResponse(responseCode = "401", description = "Autenticação necessária ou token inválido."),
        @ApiResponse(responseCode = "403", description = "Apenas ADMINISTRADOR pode cadastrar usuários."),
        @ApiResponse(responseCode = "409", description = "Login já utilizado.")
    })
    public ResponseEntity<UsuarioResponse> criar(
        @Valid @RequestBody UsuarioRequest request
    ) {
        UsuarioResponse response = service.criar(request);

        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(response.id())
            .toUri();

        return ResponseEntity.created(location).body(response);
    }
}
