package br.edu.ifpb.es.pweb3.dto;

import java.math.BigDecimal;

public record CoordenadaGeograficaResponse(

    BigDecimal latitude,

    BigDecimal longitude,

    String datumGeodesico

) {
}