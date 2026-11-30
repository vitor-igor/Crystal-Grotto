package br.edu.ifpb.es.pweb3.dto;

public record TokenResponse(
    String accessToken,
    String tokenType,
    long expiresIn
) {
}
