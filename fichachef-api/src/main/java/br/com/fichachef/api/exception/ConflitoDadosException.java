package br.com.fichachef.api.exception;

/**
 * Exceção lançada em conflitos de unicidade ou integridade referencial,
 * como nomes duplicados, insumo repetido na receita ou exclusão de insumo em uso (HTTP 409).
 */
public class ConflitoDadosException extends RuntimeException {

    public ConflitoDadosException(String message) {
        super(message);
    }
}
