package br.edu.ifpb.es.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.edu.ifpb.es.pweb3.model.enums.SituacaoExpedicao;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ExpedicaoRequest(

    @NotNull
    @Positive
    Long codExpedicao,

    @NotBlank
    @Size(max = 150)
    String titulo,

    String objetivo,

    @NotNull
    LocalDateTime dataPrevistaInicio,

    @NotNull
    LocalDateTime dataPrevistaTermino,

    @NotNull
    @PositiveOrZero
    @Digits(integer = 8, fraction = 2)
    BigDecimal orcamentoAprovado,

    @PositiveOrZero
    @Digits(integer = 8, fraction = 2)
    BigDecimal custoRealizado,

    @NotNull
    @Positive
    Integer qtdMaximaParticipantes,

    @NotNull
    SituacaoExpedicao situacao,

    @NotNull
    Boolean cancelamentoEmergencial,

    @NotNull
    @Positive
    Long cavernaId,

    @NotNull
    @Valid
    PlanoSegurancaRequest planoSeguranca

) {
}
