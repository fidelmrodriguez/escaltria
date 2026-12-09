package br.com.duxusdesafio.service;

import br.com.duxusdesafio.model.Time;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TimeDaDataTest {
    private final ApiService service = new ApiService();
    private final LocalDate domingo = LocalDate.of(2026, 3, 1);
    private final Time azul = new Time("Azul", domingo);
    private final Time verde = new Time("Verde", domingo.plusWeeks(1));

    @Test
    void encontraEscalacaoMesmoComListaForaDeOrdem() {
        assertSame(azul, service.timeDaData(domingo, List.of(verde, azul)));
    }

    @Test
    void dataNaMesmaSemanaNaoSubstituiCorrespondenciaExata() {
        assertNull(service.timeDaData(domingo.plusDays(1), List.of(azul)));
    }

    @Test
    void listaVaziaNaoPossuiEscalacao() {
        assertNull(service.timeDaData(domingo, List.of()));
    }

    @Test
    void exigeDataParaConsulta() {
        assertThrows(NullPointerException.class, () -> service.timeDaData(null, List.of(azul)));
    }
}
