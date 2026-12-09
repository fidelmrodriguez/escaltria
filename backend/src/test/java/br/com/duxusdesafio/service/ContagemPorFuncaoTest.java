package br.com.duxusdesafio.service;

import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.model.Time;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContagemPorFuncaoTest {
    private final ApiService api = new ApiService();
    private final LocalDate inicio = LocalDate.of(2026, 3, 1);
    private final Integrante ana = new Integrante(1, "Ana", "Ataque");
    private final Integrante bia = new Integrante(2, "Bia", "Suporte");
    private final Integrante caio = new Integrante(3, "Caio", "Ataque");
    private final List<Time> times = List.of(
            new Time("Azul", inicio, List.of(ana, bia)),
            new Time("Verde", inicio.plusWeeks(1), List.of(ana, caio)));

    @Test
    void somaCadaParticipacaoMesmoQuandoOIntegranteVoltaEmOutraData() {
        assertEquals(Map.of("Ataque", 3L, "Suporte", 1L), api.contagemPorFuncao(null, null, times));
    }

    @Test
    void contaDoisIntegrantesDaMesmaFuncaoNaEscalacaoSelecionada() {
        LocalDate fim = inicio.plusWeeks(1);
        assertEquals(Map.of("Ataque", 2L), api.contagemPorFuncao(fim, fim, times));
    }

    @Test
    void periodoSemParticipacoesRetornaMapaVazio() {
        assertEquals(Map.of(), api.contagemPorFuncao(null, inicio.minusDays(1), times));
    }
}
