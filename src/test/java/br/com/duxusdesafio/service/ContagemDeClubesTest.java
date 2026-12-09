package br.com.duxusdesafio.service;

import br.com.duxusdesafio.model.Time;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ContagemDeClubesTest {
    private final ApiService api = new ApiService();
    private final LocalDate dia = LocalDate.of(2026, 3, 1);
    private final List<Time> times = List.of(
            new Time("Azul", dia), new Time("Verde", dia.plusDays(7)),
            new Time("Azul", dia.plusDays(14)));

    @Test
    void periodoAbertoContaTodasAsEscalacoes() {
        assertEquals(Map.of("Azul", 2L, "Verde", 1L), api.contagemDeClubesNoPeriodo(null, null, times));
    }

    @Test
    void aceitaSomenteInicio() {
        assertEquals(Map.of("Azul", 1L), api.contagemDeClubesNoPeriodo(dia.plusDays(14), null, times));
    }

    @Test
    void aceitaSomenteFim() {
        assertEquals(Map.of("Azul", 1L), api.contagemDeClubesNoPeriodo(null, dia, times));
    }

    @Test
    void incluiOsDoisLimitesMesmoQuandoCoincidem() {
        LocalDate meio = dia.plusDays(7);
        assertEquals(Map.of("Verde", 1L), api.contagemDeClubesNoPeriodo(meio, meio, times));
    }

    @Test
    void periodoSemEscalacoesRetornaMapaVazio() {
        assertEquals(Map.of(), api.contagemDeClubesNoPeriodo(null, dia.minusDays(1), times));
    }

    @Test
    void rejeitaIntervaloInvertidoMesmoSemDados() {
        assertThrows(IllegalArgumentException.class,
                () -> api.contagemDeClubesNoPeriodo(dia.plusDays(1), dia, List.of()));
    }
}
