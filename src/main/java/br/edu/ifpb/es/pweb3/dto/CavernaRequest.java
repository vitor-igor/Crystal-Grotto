package br.edu.ifpb.es.pweb3.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CavernaRequest(

    @NotBlank
    @Size(max = 150)
    String nomeOficial,

    @NotNull
    @Positive
    Long codCadastroAmbiental,

    @NotBlank
    @Size(max = 100)
    String municipio,

    @NotBlank
    @Pattern(
        regexp = "[A-Z]{2}",
        message = "A UF deve conter duas letras maiúsculas."
    )
    String uf,

    @NotNull
    @Valid
    CoordenadaGeograficaRequest coordenadaGeografica,

    @NotNull
    @Digits(integer = 6, fraction = 2)
    BigDecimal altitude,

    @NotNull
    @PositiveOrZero
    @Digits(integer = 8, fraction = 2)
    BigDecimal extensaoConhecida,

    @NotNull
    LocalDate dataUltimaInspecao,

    @NotNull
    Boolean acessoPermitido

) {
}