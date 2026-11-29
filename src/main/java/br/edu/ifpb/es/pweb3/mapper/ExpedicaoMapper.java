package br.edu.ifpb.es.pweb3.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import br.edu.ifpb.es.pweb3.dto.ExpedicaoRequest;
import br.edu.ifpb.es.pweb3.dto.ExpedicaoResponse;
import br.edu.ifpb.es.pweb3.dto.PlanoSegurancaRequest;
import br.edu.ifpb.es.pweb3.dto.PlanoSegurancaResponse;
import br.edu.ifpb.es.pweb3.model.Expedicao;
import br.edu.ifpb.es.pweb3.model.PlanoSeguranca;

@Mapper(
    componentModel = "spring",
    uses = CavernaMapper.class,
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface ExpedicaoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "caverna", ignore = true)
    @Mapping(target = "setoresPesquisa", ignore = true)
    @Mapping(target = "autorizacoesAmbientais", ignore = true)
    @Mapping(target = "planoSeguranca", ignore = true)
    @Mapping(target = "participacoes", ignore = true)
    @Mapping(target = "utilizacoesEquipamentos", ignore = true)
    @Mapping(target = "relatorioFinal", ignore = true)
    @Mapping(target = "coletas", ignore = true)
    Expedicao toEntity(ExpedicaoRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "caverna", ignore = true)
    @Mapping(target = "setoresPesquisa", ignore = true)
    @Mapping(target = "autorizacoesAmbientais", ignore = true)
    @Mapping(target = "planoSeguranca", ignore = true)
    @Mapping(target = "participacoes", ignore = true)
    @Mapping(target = "utilizacoesEquipamentos", ignore = true)
    @Mapping(target = "relatorioFinal", ignore = true)
    @Mapping(target = "coletas", ignore = true)
    void updateEntity(
        ExpedicaoRequest request,
        @MappingTarget Expedicao expedicao
    );

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "mapaRota", ignore = true)
    @Mapping(target = "expedicao", ignore = true)
    PlanoSeguranca toEntity(PlanoSegurancaRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "mapaRota", ignore = true)
    @Mapping(target = "expedicao", ignore = true)
    void updatePlanoSeguranca(
        PlanoSegurancaRequest request,
        @MappingTarget PlanoSeguranca planoSeguranca
    );

    ExpedicaoResponse toResponse(Expedicao expedicao);

    @Mapping(
        target = "mapaRotaDisponivel",
        expression = "java(planoSeguranca.getId() != null)"
    )
    PlanoSegurancaResponse toResponse(PlanoSeguranca planoSeguranca);

}
