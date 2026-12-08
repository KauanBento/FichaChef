package br.com.fichachef.api.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Estrutura padronizada das respostas de erro retornadas pela API.
 */
public record ApiErrorResponse(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        Map<String, String> campos
) {
}
