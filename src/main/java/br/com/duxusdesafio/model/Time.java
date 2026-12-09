package br.com.duxusdesafio.model;

import java.time.LocalDate;
import java.util.Objects;

public class Time {
    private final String nomeDoClube;
    private final LocalDate data;

    public Time(String nomeDoClube, LocalDate data) {
        this.nomeDoClube = Objects.requireNonNull(nomeDoClube, "Informe o clube.");
        this.data = Objects.requireNonNull(data, "Informe a data da escalação.");
    }

    public String getNomeDoClube() {
        return nomeDoClube;
    }

    public LocalDate getData() {
        return data;
    }
}
