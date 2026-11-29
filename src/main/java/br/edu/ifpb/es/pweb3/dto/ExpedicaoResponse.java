package br.edu.ifpb.es.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.edu.ifpb.es.pweb3.model.enums.SituacaoExpedicao;

public record ExpedicaoResponse(

    Long id,

    Long codExpedicao,

    String titulo,

    String objetivo,

    LocalDateTime dataPrevistaInicio,

    LocalDateTime dataPrevistaTermino,

    BigDecimal orcamentoAprovado,

    BigDecimal custoRealizado,

    Integer qtdMaximaParticipantes,

    SituacaoExpedicao situacao,

    Boolean cancelamentoEmergencial,

    CavernaResponse caverna,

    PlanoSegurancaResponse planoSeguranca

) {
}
