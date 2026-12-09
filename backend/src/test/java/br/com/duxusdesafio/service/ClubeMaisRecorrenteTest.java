package br.com.duxusdesafio.service;

import br.com.duxusdesafio.model.Time;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ClubeMaisRecorrenteTest {
    private final ApiService api = new ApiService();
    private final LocalDate inicio = LocalDate.of(2026, 3, 1);
    private final Time azul = new Time("Azul", inicio);
    private final Time verde = new Time("Verde", inicio.plusWeeks(1));
    private final Time verdeNovamente = new Time("Verde", inicio.plusWeeks(2));

    @Test
    void maiorContagemPrevaleceSobreOrdemDoNome() {
        assertEquals("Verde", api.clubeMaisRecorrente(null, null, List.of(azul, verde, verdeNovamente)));
    }

    @Test
    void consideraApenasAsEscalacoesDoPeriodo() {
        assertEquals("Azul", api.clubeMaisRecorrente(inicio, inicio, List.of(verde, verdeNovamente, azul)));
    }

    @Test
    void desempataPeloNomeEmAmbasAsOrdensDeEntrada() {
        assertEquals("Azul", api.clubeMaisRecorrente(null, null, List.of(verde, azul)));
        assertEquals("Azul", api.clubeMaisRecorrente(null, null, List.of(azul, verde)));
    }

    @Test
    void periodoSemEscalacoesNaoTemVencedor() {
        assertNull(api.clubeMaisRecorrente(null, inicio.minusDays(1), List.of(azul)));
    }
}
