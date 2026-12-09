package br.com.duxusdesafio.service;

import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.model.Time;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IntegranteMaisUsadoTest {
    private final ApiService api = new ApiService();
    private final LocalDate inicio = LocalDate.of(2026, 3, 1);
    private final Integrante ana = new Integrante(10, "Ana", "Ataque");
    private final Integrante bia = new Integrante(2, "Bia", "Suporte");
    private final Integrante caio = new Integrante(3, "Caio", "Defesa");

    @Test
    void maiorFrequenciaPrevaleceSobreMenorId() {
        List<Time> times = List.of(
                new Time("Azul", inicio, List.of(ana, bia)),
                new Time("Verde", inicio.plusWeeks(1), List.of(ana, caio)));

        assertEquals(ana.getId(), api.integranteMaisUsado(null, null, times).getId());
    }

    @Test
    void somaParticipacoesDoMesmoIdEmInstanciasDistintas() {
        Integrante outraInstancia = new Integrante(ana.getId(), "Ana", "Ataque");
        List<Time> times = List.of(
                new Time("Azul", inicio, List.of(ana, bia)),
                new Time("Verde", inicio.plusWeeks(1), List.of(outraInstancia)));

        assertEquals(ana.getId(), api.integranteMaisUsado(null, null, times).getId());
    }

    @Test
    void homonimosComIdsDiferentesNaoCompartilhamFrequencia() {
        Integrante homonima = new Integrante(11, "Ana", "Defesa");
        List<Time> times = List.of(
                new Time("Azul", inicio, List.of(ana, bia)),
                new Time("Verde", inicio.plusWeeks(1), List.of(homonima, bia)),
                new Time("Azul", inicio.plusWeeks(2), List.of(ana)));

        assertEquals(bia.getId(), api.integranteMaisUsado(null, null, times).getId());
    }

    @Test
    void desempataPeloMenorIdIndependentementeDaOrdemDasEscalacoes() {
        Time primeiro = new Time("Azul", inicio, List.of(ana));
        Time segundo = new Time("Verde", inicio.plusWeeks(1), List.of(bia));

        assertEquals(bia.getId(), api.integranteMaisUsado(null, null, List.of(primeiro, segundo)).getId());
        assertEquals(bia.getId(), api.integranteMaisUsado(null, null, List.of(segundo, primeiro)).getId());
    }

    @Test
    void consideraApenasParticipacoesDentroDoPeriodoInclusivo() {
        LocalDate fim = inicio.plusWeeks(1);
        List<Time> times = List.of(
                new Time("Azul", inicio, List.of(bia)),
                new Time("Verde", fim, List.of(ana)),
                new Time("Azul", fim.plusWeeks(1), List.of(ana)),
                new Time("Verde", inicio.minusWeeks(1), List.of(ana)));

        assertEquals(bia.getId(), api.integranteMaisUsado(inicio, fim, times).getId());
        assertEquals(ana.getId(), api.integranteMaisUsado(fim, null, times).getId());
        assertEquals(bia.getId(), api.integranteMaisUsado(null, inicio, times).getId());
    }

    @Test
    void retornaNullQuandoNaoHaParticipacoes() {
        assertNull(api.integranteMaisUsado(null, null, List.of()));
        assertNull(api.integranteMaisUsado(null, null, List.of(new Time("Azul", inicio))));
        assertNull(api.integranteMaisUsado(null, inicio.minusDays(1),
                List.of(new Time("Azul", inicio, List.of(ana)))));
    }

    @Test
    void rejeitaPeriodoInvertidoMesmoSemEscalacoes() {
        assertThrows(IllegalArgumentException.class,
                () -> api.integranteMaisUsado(inicio.plusDays(1), inicio, List.of()));
    }
}
