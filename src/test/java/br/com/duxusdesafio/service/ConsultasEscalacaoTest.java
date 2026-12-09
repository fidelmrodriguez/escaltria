package br.com.duxusdesafio.service;

import br.com.duxusdesafio.model.ComposicaoTime;
import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.model.Time;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsultasEscalacaoTest {
    private final ApiService api = new ApiService();
    private final LocalDate inicio = LocalDate.of(2026, 3, 1);
    private final Integrante ana = new Integrante(1, "Ana", "Ataque");
    private final Integrante bia = new Integrante(2, "Bia", "Suporte");
    private final Integrante caio = new Integrante(3, "Caio", "Ataque");

    @Test
    void seteConsultasSaoCoerentesSobreOMesmoHistorico() {
        Time primeira = new Time("Azul", inicio, List.of(bia, ana));
        Time segunda = new Time(" Azul ", inicio.plusWeeks(1), List.of(ana, bia));
        Time terceira = new Time("Verde", inicio.plusWeeks(2), List.of(ana, caio));
        Time foraDoPeriodo = new Time("Verde", inicio.plusWeeks(3), List.of(caio));
        List<Time> times = new ArrayList<>(List.of(terceira, foraDoPeriodo, primeira, segunda));
        List<Time> ordemOriginal = List.copyOf(times);
        LocalDate fim = inicio.plusWeeks(2);

        Time encontrada = api.timeDaData(inicio, times);
        assertEquals(primeira, encontrada);
        assertEquals(List.of(bia, ana), encontrada.getComposicao().stream()
                .map(ComposicaoTime::getIntegrante).collect(Collectors.toList()));
        assertEquals(ana.getId(), api.integranteMaisUsado(inicio, fim, times).getId());
        assertEquals(List.of("Ana", "Bia"), api.integrantesDoTimeMaisRecorrente(inicio, fim, times));
        assertEquals("Ataque", api.funcaoMaisRecorrente(inicio, fim, times));
        assertEquals("Azul", api.clubeMaisRecorrente(inicio, fim, times));
        assertEquals(Map.of("Azul", 2L, "Verde", 1L), api.contagemDeClubesNoPeriodo(inicio, fim, times));
        assertEquals(Map.of("Ataque", 4L, "Suporte", 2L), api.contagemPorFuncao(inicio, fim, times));

        assertEquals(ordemOriginal, times);
        assertEquals(List.of(bia, ana), primeira.getComposicao().stream()
                .map(ComposicaoTime::getIntegrante).collect(Collectors.toList()));
    }

    @Test
    void desempataComposicoesQuandoUmaSequenciaEFormaPrefixoDaOutra() {
        Time menor = new Time("Azul", inicio, List.of(ana));
        Time maior = new Time("Azul", inicio.plusWeeks(1), List.of(ana, bia));
        assertEquals(List.of("Ana"), api.integrantesDoTimeMaisRecorrente(null, null, List.of(maior, menor)));
        assertEquals(List.of("Ana"), api.integrantesDoTimeMaisRecorrente(null, null, List.of(menor, maior)));
    }
}
