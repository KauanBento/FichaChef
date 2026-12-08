package br.com.fichachef.api.exception;

/**
 * Exceção lançada quando um recurso solicitado (ingrediente, receita, etc.)
 * não é encontrado no banco de dados (HTTP 404).
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String message) {
        super(message);
    }
}
