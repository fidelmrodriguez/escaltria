package br.com.duxusdesafio.service.exception;

import java.util.List;

/** Indica IDs de integrantes que não correspondem a registros cadastrados. */
public class IntegrantesNaoEncontradosException extends RuntimeException {
    private final List<Long> ids;

    public IntegrantesNaoEncontradosException(List<Long> ids) {
        super("Integrantes não encontrados: " + ids + ".");
        this.ids = List.copyOf(ids);
    }

    public List<Long> getIds() {
        return ids;
    }
}
