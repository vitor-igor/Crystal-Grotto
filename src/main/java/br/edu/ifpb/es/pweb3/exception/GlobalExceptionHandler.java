package br.edu.ifpb.es.pweb3.exception;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import br.edu.ifpb.es.pweb3.dto.ApiErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> tratarFalhaAutenticacao(
        AuthenticationException exception,
        HttpServletRequest request
    ) {
        return criarResposta(
            HttpStatus.UNAUTHORIZED,
            "Credenciais inválidas.",
            request.getRequestURI(),
            Map.of()
        );
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ApiErrorResponse> tratarNaoEncontrado(
        RecursoNaoEncontradoException exception,
        HttpServletRequest request
    ) {
        return criarResposta(
            HttpStatus.NOT_FOUND,
            exception.getMessage(),
            request.getRequestURI(),
            Map.of()
        );
    }

    @ExceptionHandler({
        RecursoDuplicadoException.class,
        DataIntegrityViolationException.class
    })
    public ResponseEntity<ApiErrorResponse> tratarConflito(
        Exception exception,
        HttpServletRequest request
    ) {
        String mensagem = exception instanceof RecursoDuplicadoException
            ? exception.getMessage()
            : "A operação não pôde ser realizada devido a uma restrição de integridade.";

        return criarResposta(
            HttpStatus.CONFLICT,
            mensagem,
            request.getRequestURI(),
            Map.of()
        );
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiErrorResponse> tratarArquivoMuitoGrande(
        MaxUploadSizeExceededException exception,
        HttpServletRequest request
    ) {
        return criarResposta(
            HttpStatus.PAYLOAD_TOO_LARGE,
            "O arquivo enviado excede o tamanho máximo permitido.",
            request.getRequestURI(),
            Map.of()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> tratarValidacao(
        MethodArgumentNotValidException exception,
        HttpServletRequest request
    ) {
        Map<String, String> erros = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .collect(Collectors.toMap(
                erro -> erro.getField(),
                erro -> erro.getDefaultMessage(),
                (mensagemExistente, novaMensagem) -> mensagemExistente
            ));

        return criarResposta(
            HttpStatus.BAD_REQUEST,
            "Um ou mais campos apresentam valores inválidos.",
            request.getRequestURI(),
            erros
        );
    }

    @ExceptionHandler({
        IllegalArgumentException.class,
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class,
        MissingServletRequestPartException.class
    })
    public ResponseEntity<ApiErrorResponse> tratarRequisicaoInvalida(
        Exception exception,
        HttpServletRequest request
    ) {
        String mensagem;

        if (exception instanceof IllegalArgumentException) {
            mensagem = exception.getMessage();
        } else if (exception instanceof MethodArgumentTypeMismatchException mismatch) {
            mensagem = "Valor inválido para o parâmetro: " + mismatch.getName() + ".";
        } else if (exception instanceof MissingServletRequestPartException) {
            mensagem = "A requisição não contém todas as partes obrigatórias.";
        } else {
            mensagem = "O corpo da requisição possui formato ou conteúdo inválido.";
        }

        return criarResposta(
            HttpStatus.BAD_REQUEST,
            mensagem,
            request.getRequestURI(),
            Map.of()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> tratarErroInterno(
        Exception exception,
        HttpServletRequest request
    ) {
        return criarResposta(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Ocorreu um erro interno ao processar a requisição.",
            request.getRequestURI(),
            Map.of()
        );
    }

    private ResponseEntity<ApiErrorResponse> criarResposta(
        HttpStatus status,
        String mensagem,
        String caminho,
        Map<String, String> erros
    ) {
        ApiErrorResponse resposta = new ApiErrorResponse(
            Instant.now(),
            status.value(),
            mensagem,
            caminho,
            erros
        );

        return ResponseEntity.status(status).body(resposta);
    }

}