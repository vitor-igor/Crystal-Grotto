package br.edu.ifpb.es.pweb3.dto;

import java.util.List;

public record PlanoSegurancaResponse(

    Long id,

    List<String> procedimentosEvacuacao,

    String pontoExternoEncontro,

    Integer tempoMaximoSemComunicacao,

    String telefoneEmergencia,

    Boolean necessitaEquipeMedica,

    Boolean mapaRotaDisponivel

) {
}
