package br.com.duxusdesafio.web.exception;

/** Indica um parâmetro HTTP incompatível com o contrato da API. */
public class ParametroInvalidoException extends RuntimeException {

    public ParametroInvalidoException(String mensagem) {
        super(mensagem);
    }
}
