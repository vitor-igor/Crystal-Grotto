package br.edu.ifpb.es.pweb3.security;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import br.edu.ifpb.es.pweb3.dto.ApiErrorResponse;
import tools.jackson.databind.json.JsonMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class SegurancaResponseHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final JsonMapper mapper;

    public SegurancaResponseHandler(JsonMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void commence(
        HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException exception
    ) throws IOException, ServletException {
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        escreverErro(
            request,
            response,
            HttpStatus.UNAUTHORIZED,
            "Autenticação necessária ou token inválido."
        );
    }

    @Override
    public void handle(
        HttpServletRequest request,
        HttpServletResponse response,
        AccessDeniedException exception
    ) throws IOException, ServletException {
        escreverErro(
            request,
            response,
            HttpStatus.FORBIDDEN,
            "Usuário autenticado não possui permissão para esta operação."
        );
    }

    private void escreverErro(
        HttpServletRequest request,
        HttpServletResponse response,
        HttpStatus status,
        String mensagem
    ) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        ApiErrorResponse erro = new ApiErrorResponse(
            Instant.now(),
            status.value(),
            mensagem,
            request.getRequestURI(),
            Map.of()
        );

        mapper.writeValue(response.getOutputStream(), erro);
    }
}
