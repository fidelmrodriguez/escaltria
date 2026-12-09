package br.com.duxusdesafio.web.exception;

/** Indica que o recurso solicitado não existe. */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
