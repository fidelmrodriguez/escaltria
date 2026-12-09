package br.com.duxusdesafio.service;

import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.model.Time;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FuncaoMaisRecorrenteTest {
    private final ApiService api = new ApiService();
    private final LocalDate inicio = LocalDate.of(2026, 3, 1);
    private final Integrante bia = new Integrante(1, "Bia", "Suporte");
    private final Integrante ana = new Integrante(2, "Ana", "Ataque");
    private final Time primeiro = new Time("Azul", inicio, List.of(bia, ana));
    private final Time segundo = new Time("Verde", inicio.plusWeeks(1), List.of(bia));

    @Test
    void priorizaQuantidadeDeParticipacoes() {
        assertEquals("Suporte", api.funcaoMaisRecorrente(null, null, List.of(primeiro, segundo)));
    }

    @Test
    void desempataPeloNomeDentroDoPeriodo() {
        assertEquals("Ataque", api.funcaoMaisRecorrente(inicio, inicio, List.of(segundo, primeiro)));
    }

    @Test
    void retornaNullQuandoNaoHaParticipacoes() {
        assertNull(api.funcaoMaisRecorrente(null, inicio.minusDays(1), List.of(primeiro)));
    }
}
