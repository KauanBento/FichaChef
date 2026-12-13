package br.com.fichachef.api.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Intercepta exceções lançadas pelos controllers e services e devolve
 * respostas HTTP consistentes em JSON para o frontend.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ApiErrorResponse> handleRecursoNaoEncontrado(RecursoNaoEncontradoException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage(), null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleRotaNaoEncontrada(NoResourceFoundException ex) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Endpoint não encontrado",
                "A rota solicitada não existe nesta API.",
                null
        );
    }

    @ExceptionHandler(ConflitoDadosException.class)
    public ResponseEntity<ApiErrorResponse> handleConflitoDados(ConflitoDadosException ex) {
        return buildResponse(HttpStatus.CONFLICT, "Conflito de dados", ex.getMessage(), null);
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<ApiErrorResponse> handleConcorrencia(PessimisticLockingFailureException ex) {
        return buildResponse(
                HttpStatus.CONFLICT,
                "Conflito de concorrência",
                "O recurso está sendo atualizado por outra operação simultânea. Tente novamente.",
                null
        );
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ApiErrorResponse> handleRegraNegocio(RegraNegocioException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Violação de regra de negócio", ex.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidacaoCampos(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Erro de validação",
                "Um ou mais campos informados são inválidos.",
                campos
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTipoParametroInvalido(MethodArgumentTypeMismatchException ex) {
        String mensagem = "O parâmetro \"" + ex.getName() + "\" recebeu um valor inválido.";
        return buildResponse(HttpStatus.BAD_REQUEST, "Parâmetro inválido", mensagem, null);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> handleParametroObrigatorioAusente(
            MissingServletRequestParameterException ex
    ) {
        String mensagem = "O parâmetro obrigatório \"" + ex.getParameterName() + "\" não foi informado.";
        return buildResponse(HttpStatus.BAD_REQUEST, "Parâmetro ausente", mensagem, null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleJsonInvalido(HttpMessageNotReadableException ex) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "Não foi possível ler o corpo da requisição. Verifique os tipos de dados e valores permitidos.",
                null
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleMetodoNaoPermitido(HttpRequestMethodNotSupportedException ex) {
        return buildResponse(
                HttpStatus.METHOD_NOT_ALLOWED,
                "Método HTTP não permitido",
                "O método " + ex.getMethod() + " não é suportado para este endpoint.",
                null
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleIntegridadeBanco(DataIntegrityViolationException ex) {
        return buildResponse(
                HttpStatus.CONFLICT,
                "Violação de integridade",
                "A operação não pôde ser concluída porque viola uma restrição de integridade do banco de dados.",
                null
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleErroInesperado(Exception ex) {
        LOGGER.error("Erro inesperado ao processar requisição", ex);
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno do servidor",
                "Ocorreu um erro inesperado ao processar a solicitação.",
                null
        );
    }

    private ResponseEntity<ApiErrorResponse> buildResponse(
            HttpStatus status,
            String erro,
            String mensagem,
            Map<String, String> campos
    ) {
        ApiErrorResponse body = new ApiErrorResponse(
                LocalDateTime.now(),
                status.value(),
                erro,
                mensagem,
                campos
        );
        return ResponseEntity.status(status).body(body);
    }
}
