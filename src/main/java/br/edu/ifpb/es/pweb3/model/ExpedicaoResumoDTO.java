package br.edu.ifpb.es.pweb3.model;

import java.time.LocalDateTime;

import br.edu.ifpb.es.pweb3.model.enums.SituacaoExpedicao;

public record ExpedicaoResumoDTO(
    Long codExpedicao,
    String titulo,
    String nomeCaverna,
    LocalDateTime dataPrevistaInicio,
    SituacaoExpedicao situacao
) {}