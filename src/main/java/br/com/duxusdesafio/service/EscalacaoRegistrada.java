package br.com.duxusdesafio.service;

import br.com.duxusdesafio.model.Integrante;

import java.time.LocalDate;
import java.util.List;

/** Representação de uma escalação persistida, incluindo o identificador do cadastro. */
public record EscalacaoRegistrada(long id, String clube, LocalDate data, List<Integrante> integrantes) {
    public EscalacaoRegistrada {
        integrantes = List.copyOf(integrantes);
    }
}
