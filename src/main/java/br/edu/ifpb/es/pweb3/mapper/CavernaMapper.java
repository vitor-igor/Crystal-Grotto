package br.edu.ifpb.es.pweb3.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import br.edu.ifpb.es.pweb3.dto.CavernaRequest;
import br.edu.ifpb.es.pweb3.dto.CavernaResponse;
import br.edu.ifpb.es.pweb3.dto.CoordenadaGeograficaRequest;
import br.edu.ifpb.es.pweb3.dto.CoordenadaGeograficaResponse;
import br.edu.ifpb.es.pweb3.model.Caverna;
import br.edu.ifpb.es.pweb3.model.CoordenadaGeografica;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface CavernaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "setoresPesquisa", ignore = true)
    @Mapping(target = "expedicoes", ignore = true)
    Caverna toEntity(CavernaRequest request);

    CavernaResponse toResponse(Caverna caverna);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "setoresPesquisa", ignore = true)
    @Mapping(target = "expedicoes", ignore = true)
    void updateEntity(
        CavernaRequest request,
        @MappingTarget Caverna caverna
    );

    CoordenadaGeografica toEntity(
        CoordenadaGeograficaRequest request
    );

    CoordenadaGeograficaResponse toResponse(
        CoordenadaGeografica coordenadaGeografica
    );

}