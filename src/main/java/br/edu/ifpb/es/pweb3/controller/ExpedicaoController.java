package br.edu.ifpb.es.pweb3.controller;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import br.edu.ifpb.es.pweb3.dto.ExpedicaoFiltroDTO;
import br.edu.ifpb.es.pweb3.dto.ExpedicaoRequest;
import br.edu.ifpb.es.pweb3.dto.ExpedicaoResponse;
import br.edu.ifpb.es.pweb3.model.enums.SituacaoExpedicao;
import br.edu.ifpb.es.pweb3.service.ExpedicaoService;
import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Encoding;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.parameters.RequestBody;

@RestController
@RequestMapping("/api/expedicoes")
@Tag(name = "Expedições", description = "Operações de gerenciamento de expedições")
public class ExpedicaoController {

    private static final Set<String> CAMPOS_ORDENAVEIS = Set.of(
        "id",
        "codExpedicao",
        "titulo",
        "dataPrevistaInicio",
        "dataPrevistaTermino",
        "orcamentoAprovado",
        "custoRealizado",
        "qtdMaximaParticipantes",
        "situacao",
        "cancelamentoEmergencial"
    );

    private final ExpedicaoService service;

    public ExpedicaoController(ExpedicaoService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
        summary = "Cadastrar expedição",
        description = "Cadastra uma expedição e seu plano de segurança, incluindo o arquivo do mapa de rota."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Expedição cadastrada com sucesso.",
            headers = @Header(
                name = "Location",
                description = "URI da expedição criada",
                schema = @Schema(type = "string", format = "uri")
            ),
            content = @Content(
                schema = @Schema(implementation = ExpedicaoResponse.class)
            )
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou mapa de rota ausente."),
        @ApiResponse(responseCode = "413", description = "Arquivo do mapa de rota excede o tamanho permitido."),
        @ApiResponse(responseCode = "404", description = "Caverna não encontrada."),
        @ApiResponse(responseCode = "409", description = "Código de expedição já utilizado.")
    })
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<ExpedicaoResponse> criar(
        @RequestBody(
            content = @Content(
                schema = @Schema(implementation = ExpedicaoRequest.class),
                encoding = @Encoding(
                    name = "expedicao",
                    contentType = MediaType.APPLICATION_JSON_VALUE
                )
            )
        )
        @Parameter(description = "Dados da expedição em JSON, enviados como uma parte do multipart.")
        @Valid @RequestPart("expedicao") ExpedicaoRequest request,

        @Parameter(
            description = "Arquivo PDF do mapa de rota do plano de segurança.",
            content = @Content(
                mediaType = "application/pdf",
                schema = @Schema(type = "string", format = "binary")
            )
        )
        @RequestPart("mapaRota") MultipartFile mapaRota
    ) {
        ExpedicaoResponse response = service.criar(request, mapaRota);

        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(response.id())
            .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(
        summary = "Listar expedições",
        description = "Lista expedições com paginação, ordenação e filtros opcionais. A consulta é construída com Criteria API."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Lista de expedições retornada com sucesso."
        ),
        @ApiResponse(responseCode = "400", description = "Parâmetros de filtro, paginação ou ordenação inválidos.")
    })
    public ResponseEntity<Page<ExpedicaoResponse>> listar(
        @Parameter(description = "Filtra pela situação da expedição.", example = "PLANEJADA")
        @RequestParam(name = "situacao", required = false)
        SituacaoExpedicao situacao,

        @Parameter(description = "Data/hora inicial do período, em ISO 8601.", example = "2026-01-01T08:00:00")
        @RequestParam(name = "dataInicio", required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime dataInicio,

        @Parameter(description = "Data/hora final do período, em ISO 8601.", example = "2026-12-31T18:00:00")
        @RequestParam(name = "dataFim", required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime dataFim,

        @Parameter(description = "Orçamento aprovado mínimo.", example = "10000.00")
        @RequestParam(name = "orcamentoMinimo", required = false)
        BigDecimal orcamentoMinimo,

        @Parameter(description = "Identificador da caverna associada.", example = "1")
        @RequestParam(name = "cavernaId", required = false)
        Long cavernaId,

        @Parameter(description = "Número da página, começando em zero.", example = "0")
        @RequestParam(name = "page", defaultValue = "0")
        int page,

        @Parameter(description = "Quantidade de registros por página (máximo 100).", example = "10")
        @RequestParam(name = "size", defaultValue = "10")
        int size,

        @Parameter(description = "Atributo utilizado para ordenação.", example = "dataPrevistaInicio")
        @RequestParam(name = "sortBy", defaultValue = "id")
        String sortBy,

        @Parameter(description = "Direção da ordenação: asc ou desc.", example = "asc")
        @RequestParam(name = "direction", defaultValue = "asc")
        String direction
    ) {
        if (page < 0) {
            throw new IllegalArgumentException(
                "O número da página não pode ser negativo."
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                "O tamanho da página deve estar entre 1 e 100."
            );
        }

        if (!CAMPOS_ORDENAVEIS.contains(sortBy)) {
            throw new IllegalArgumentException(
                "Campo de ordenação inválido: " + sortBy
            );
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                "A direção deve ser 'asc' ou 'desc'."
            );
        }

        ExpedicaoFiltroDTO filtros = new ExpedicaoFiltroDTO();
        filtros.setSituacao(situacao);
        filtros.setDataInicio(dataInicio);
        filtros.setDataFim(dataFim);
        filtros.setOrcamentoMinimo(orcamentoMinimo);
        filtros.setCavernaId(cavernaId);

        Sort sort = Sort.by(sortDirection, sortBy);
        PageRequest pageable = PageRequest.of(page, size, sort);

        Page<ExpedicaoResponse> expedicoes = service.listar(filtros, pageable);

        return ResponseEntity.ok(expedicoes);
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Consultar expedição",
        description = "Busca uma expedição pelo seu identificador."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Expedição encontrada.",
            content = @Content(
                schema = @Schema(implementation = ExpedicaoResponse.class)
            )
        ),
        @ApiResponse(responseCode = "404", description = "Expedição não encontrada.")
    })
    public ResponseEntity<ExpedicaoResponse> buscarPorId(
        @Parameter(description = "Identificador da expedição.", example = "1")
        @PathVariable Long id
    ) {
        ExpedicaoResponse response = service.buscarPorId(id);

        return ResponseEntity.ok(response);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
        summary = "Atualizar expedição",
        description = "Atualiza integralmente os dados da expedição, do plano de segurança e do mapa de rota."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Expedição atualizada.",
            content = @Content(
                schema = @Schema(implementation = ExpedicaoResponse.class)
            )
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou mapa de rota ausente."),
        @ApiResponse(responseCode = "413", description = "Arquivo do mapa de rota excede o tamanho permitido."),
        @ApiResponse(responseCode = "404", description = "Expedição ou caverna não encontrada."),
        @ApiResponse(responseCode = "409", description = "Código de expedição já utilizado.")
    })
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<ExpedicaoResponse> atualizar(
        @Parameter(description = "Identificador da expedição.", example = "1")
        @PathVariable Long id,

        @RequestBody(
            content = @Content(
                schema = @Schema(implementation = ExpedicaoRequest.class),
                encoding = @Encoding(
                    name = "expedicao",
                    contentType = MediaType.APPLICATION_JSON_VALUE
                )
            )
        )
        @Parameter(description = "Dados completos da expedição em JSON, enviados como uma parte do multipart.")
        @Valid @RequestPart("expedicao") ExpedicaoRequest request,

        @Parameter(
            description = "Novo arquivo PDF do mapa de rota do plano de segurança.",
            content = @Content(
                mediaType = "application/pdf",
                schema = @Schema(type = "string", format = "binary")
            )
        )
        @RequestPart("mapaRota") MultipartFile mapaRota
    ) {
        ExpedicaoResponse response = service.atualizar(id, request, mapaRota);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Remover expedição",
        description = "Remove uma expedição existente."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Expedição removida."),
        @ApiResponse(responseCode = "404", description = "Expedição não encontrada."),
        @ApiResponse(responseCode = "409", description = "Não foi possível remover a expedição devido a restrições de integridade.")
    })
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<Void> remover(
        @Parameter(description = "Identificador da expedição.", example = "1")
        @PathVariable Long id
    ) {
        service.remover(id);

        return ResponseEntity.noContent().build();
    }

}
