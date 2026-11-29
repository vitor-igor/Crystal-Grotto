package br.edu.ifpb.es.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.edu.ifpb.es.pweb3.model.enums.SituacaoExpedicao;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExpedicaoFiltroDTO {

    private SituacaoExpedicao situacao;

    private LocalDateTime dataInicio;

    private LocalDateTime dataFim;

    private BigDecimal orcamentoMinimo;

    private Long cavernaId;
}