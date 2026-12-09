package br.com.duxusdesafio.service;

import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.model.Time;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TimeMaisRecorrenteTest {
    private final ApiService api = new ApiService();
    private final LocalDate inicio = LocalDate.of(2026, 3, 1);
    private final Integrante ana = new Integrante(2, "Ana", "Ataque");
    private final Integrante bia = new Integrante(10, "Bia", "Suporte");
    private final Integrante caio = new Integrante(3, "Caio", "Defesa");

    private Time time(String clube, int dia, Integrante... integrantes) {
        return new Time(clube, inicio.plusDays(dia), List.of(integrantes));
    }

    @Test void agrupaIdsIndependentementeDaOrdemEDaInstancia() {
        assertEquals(List.of("Ana", "Bia"), api.integrantesDoTimeMaisRecorrente(null, null, List.of(
                time("Verde", 0, caio), time("Azul", 7, bia, ana),
                time("Azul", 14, new Integrante(2, "Ana", "Ataque"), bia))));
    }

    @Test void naoUneComposicoesDiferentesDoMesmoClube() {
        assertEquals(List.of("Caio"), api.integrantesDoTimeMaisRecorrente(null, null, List.of(
                time("Azul", 0, ana), time("Azul", 7, ana, bia), time("Azul", 14, bia),
                time("Verde", 21, caio), time("Verde", 28, caio))));
    }

    @Test void naoAgrupaMesmosIdsDeClubesDiferentes() {
        assertEquals(List.of("Caio"), api.integrantesDoTimeMaisRecorrente(null, null, List.of(
                time("Azul", 0, ana), time("Branco", 7, ana), time("Verde", 14, ana),
                time("Verde", 21, caio), time("Verde", 28, caio))));
    }

    @Test void distingueHomonimosEConservaNomesRepetidos() {
        Integrante outraAna = new Integrante(4, "Ana", "Defesa");
        assertEquals(List.of("Ana", "Ana"), api.integrantesDoTimeMaisRecorrente(null, null, List.of(
                time("Azul", 0, ana), time("Azul", 7, outraAna),
                time("Azul", 14, ana, outraAna), time("Azul", 21, outraAna, ana))));
    }

    @Test void desempataPorClubeDepoisPorIdsNumericamente() {
        Time a = time("Azul", 0, bia);
        Time b = time("Azul", 7, ana);
        Time c = time("Verde", 14, caio);
        assertEquals(List.of("Ana"), api.integrantesDoTimeMaisRecorrente(null, null, List.of(a,b,c)));
        assertEquals(List.of("Ana"), api.integrantesDoTimeMaisRecorrente(null, null, List.of(c,b,a)));
    }

    @Test void respeitaLimitesInclusivosEOpcionais() {
        List<Time> times = List.of(time("Azul", 0, ana), time("Azul", 7, ana),
                time("Verde", 14, bia), time("Verde", 21, bia));
        assertEquals(List.of("Ana"), api.integrantesDoTimeMaisRecorrente(null, inicio.plusDays(7), times));
        assertEquals(List.of("Bia"), api.integrantesDoTimeMaisRecorrente(inicio.plusDays(14), null, times));
        assertEquals(List.of("Bia"), api.integrantesDoTimeMaisRecorrente(inicio.plusDays(14), inicio.plusDays(14), times));
    }

    @Test void retornaListaVaziaSemComposicoes() {
        assertEquals(List.of(), api.integrantesDoTimeMaisRecorrente(null, null, List.of()));
        assertEquals(List.of(), api.integrantesDoTimeMaisRecorrente(null, null, List.of(time("Azul", 0))));
        assertEquals(List.of(), api.integrantesDoTimeMaisRecorrente(null, inicio.minusDays(1), List.of(time("Azul", 0, ana))));
    }

    @Test void rejeitaPeriodoInvertido() {
        assertThrows(IllegalArgumentException.class, () -> api.integrantesDoTimeMaisRecorrente(inicio.plusDays(1), inicio, List.of()));
    }
}
