package br.com.fichachef.api.exception;

/**
 * Exceção lançada quando uma operação viola uma regra de negócio do domínio,
 * como saldo insuficiente em estoque ou movimentação inválida (HTTP 400).
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String message) {
        super(message);
    }
}
