package br.edu.ifpb.es.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CavernaResponse(

    Long id,

    String nomeOficial,

    Long codCadastroAmbiental,

    String municipio,

    String uf,

    CoordenadaGeograficaResponse coordenadaGeografica,

    BigDecimal altitude,

    BigDecimal extensaoConhecida,

    LocalDate dataUltimaInspecao,

    Boolean acessoPermitido

) {
}