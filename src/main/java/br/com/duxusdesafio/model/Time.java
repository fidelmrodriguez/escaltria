package br.com.duxusdesafio.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Time {
    private final String nomeDoClube;
    private final LocalDate data;

    private final List<ComposicaoTime> composicao;

    public Time(String nomeDoClube, LocalDate data) {
        this(nomeDoClube, data, List.of());
    }

    public Time(String nomeDoClube, LocalDate data, List<Integrante> integrantes) {
        if (nomeDoClube == null || nomeDoClube.isBlank()) {
            throw new IllegalArgumentException("Informe o clube.");
        }
        this.nomeDoClube = nomeDoClube.strip();
        this.data = Objects.requireNonNull(data, "Informe a data da escalação.");
        Set<Long> ids = new HashSet<>();
        List<ComposicaoTime> vinculos = new ArrayList<>();
        for (Integrante integrante : integrantes) {
            if (!ids.add(integrante.getId())) {
                throw new IllegalArgumentException("Integrante repetido na escalação.");
            }
            vinculos.add(new ComposicaoTime(this, integrante));
        }
        this.composicao = List.copyOf(vinculos);
    }

    public List<ComposicaoTime> getComposicao() {
        return composicao;
    }

    public String getNomeDoClube() {
        return nomeDoClube;
    }

    public LocalDate getData() {
        return data;
    }
}
