package br.com.duxusdesafio.service.exception;

import java.time.LocalDate;

/** Indica que a data solicitada já está ocupada por outra escalação. */
public class EscalacaoConflitoException extends RuntimeException {
    private final LocalDate data;

    public EscalacaoConflitoException(LocalDate data) {
        this(data, null);
    }

    public EscalacaoConflitoException(LocalDate data, Throwable causa) {
        super("Já existe uma escalação para a data " + data + ".", causa);
        this.data = data;
    }

    public LocalDate getData() {
        return data;
    }
}
