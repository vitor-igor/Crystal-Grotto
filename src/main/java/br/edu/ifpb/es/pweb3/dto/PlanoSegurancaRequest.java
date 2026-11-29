package br.edu.ifpb.es.pweb3.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PlanoSegurancaRequest(

    @NotNull
    List<@NotBlank @Size(max = 255) String> procedimentosEvacuacao,

    @NotBlank
    @Size(max = 200)
    String pontoExternoEncontro,

    @NotNull
    @Positive
    Integer tempoMaximoSemComunicacao,

    @NotBlank
    @Size(max = 20)
    String telefoneEmergencia,

    @NotNull
    Boolean necessitaEquipeMedica

) {
}
