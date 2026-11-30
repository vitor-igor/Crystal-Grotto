package br.edu.ifpb.es.pweb3.controller;

import java.net.URI;
import java.util.Set;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import br.edu.ifpb.es.pweb3.dto.CavernaRequest;
import br.edu.ifpb.es.pweb3.dto.CavernaResponse;
import br.edu.ifpb.es.pweb3.service.CavernaService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.headers.Header;

@RestController
@RequestMapping("/api/cavernas")
@Tag(name = "Cavernas", description = "Operações de gerenciamento de cavernas")
public class CavernaController {

    private static final Set<String> CAMPOS_ORDENAVEIS = Set.of(
        "id",
        "nomeOficial",
        "codCadastroAmbiental",
        "municipio",
        "uf",
        "altitude",
        "extensaoConhecida",
        "dataUltimaInspecao",
        "acessoPermitido"
    );

    private final CavernaService service;

    public CavernaController(CavernaService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
        summary = "Cadastrar caverna",
        description = "Cadastra uma nova caverna."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Caverna cadastrada com sucesso.",
            headers = @Header(
                name = "Location",
                description = "URI da caverna criada",
                schema = @Schema(type = "string", format = "uri")
            ),
            content = @Content(
                schema = @Schema(implementation = CavernaResponse.class)
            )
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos."),
        @ApiResponse(responseCode = "409", description = "Código de cadastro ambiental já utilizado.")
    })
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<CavernaResponse> criar(
        @Valid @RequestBody CavernaRequest request
    ) {
        CavernaResponse response = service.criar(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(
        summary = "Listar cavernas",
        description = "Lista cavernas com paginação e ordenação."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Lista de cavernas retornada com sucesso."
        ),
        @ApiResponse(responseCode = "400", description = "Parâmetros de paginação ou ordenação inválidos.")
    })
    public ResponseEntity<Page<CavernaResponse>> listar(
        @Parameter(description = "Número da página, começando em zero.", example = "0")
        @RequestParam(name = "page", defaultValue = "0")
        int page,

        @Parameter(description = "Quantidade de registros por página (máximo 100).", example = "10")
        @RequestParam(name = "size", defaultValue = "10")
        int size,

        @Parameter(description = "Atributo utilizado para ordenação.", example = "nomeOficial")
        @RequestParam(name = "sortBy", defaultValue = "id")
        String sortBy,

        @Parameter(description = "Direção da ordenação: asc ou desc.", example = "asc")
        @RequestParam(name = "direction", defaultValue = "asc")
        String direction
    ) {
        if(page < 0) {
            throw new IllegalArgumentException(
                "O número da página não pode ser negativo."
            );
        }

        if(size < 1 || size > 100) {
            throw new IllegalArgumentException(
                "O tamanho da página deve estar entre 1 e 100."
            );
        }

        if(!CAMPOS_ORDENAVEIS.contains(sortBy)) {
            throw new IllegalArgumentException(
                "Campo de ordenação inválido: " + sortBy
            );
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch(IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                "A direção deve ser 'asc' ou 'desc'."
            );
        }

        Sort sort = Sort.by(sortDirection, sortBy);

        PageRequest pageable = PageRequest.of(page, size, sort);

        Page<CavernaResponse> cavernas = service.listar(pageable);

        return ResponseEntity.ok(cavernas);
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Consultar caverna",
        description = "Busca uma caverna pelo seu identificador."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Caverna encontrada.",
            content = @Content(
                schema = @Schema(implementation = CavernaResponse.class)
            )
        ),
        @ApiResponse(responseCode = "404", description = "Caverna não encontrada.")
    })
    public ResponseEntity<CavernaResponse> buscarPorId(
        @Parameter(description = "Identificador da caverna.", example = "1")
        @PathVariable Long id
    ) {
        CavernaResponse response = service.buscarPorId(id);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Atualizar caverna",
        description = "Atualiza integralmente os dados de uma caverna existente."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Caverna atualizada.",
            content = @Content(
                schema = @Schema(implementation = CavernaResponse.class)
            )
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos."),
        @ApiResponse(responseCode = "404", description = "Caverna não encontrada."),
        @ApiResponse(responseCode = "409", description = "Código de cadastro ambiental já utilizado.")
    })
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<CavernaResponse> atualizar(
        @Parameter(description = "Identificador da caverna.", example = "1")
        @PathVariable Long id,

        @Valid @RequestBody CavernaRequest request
    ) {
        CavernaResponse response = service.atualizar(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Remover caverna",
        description = "Remove uma caverna existente."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Caverna removida."),
        @ApiResponse(responseCode = "404", description = "Caverna não encontrada."),
        @ApiResponse(responseCode = "409", description = "Não foi possível remover a caverna devido a restrições de integridade.")
    })
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<Void> remover(
        @Parameter(description = "Identificador da caverna.", example = "1")
        @PathVariable Long id
    ) {
        service.remover(id);

        return ResponseEntity.noContent().build();
    }

}