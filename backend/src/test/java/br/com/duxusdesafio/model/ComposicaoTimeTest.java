package br.com.duxusdesafio.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ComposicaoTimeTest {
    private final LocalDate data = LocalDate.of(2026, 3, 1);
    private final Integrante ana = new Integrante(1, "Ana", "Suporte");

    @Test
    void aceitaHomonimosComIdsDistintos() {
        Time time = new Time("Azul", data, List.of(ana, new Integrante(2, "Ana", "Ataque")));
        assertEquals(2, time.getComposicao().size());
        assertSame(time, time.getComposicao().get(0).getTime());
        assertSame(ana, time.getComposicao().get(0).getIntegrante());
    }

    @Test
    void rejeitaIdDuplicadoMesmoEmObjetosDistintos() {
        Integrante outro = new Integrante(1, "Ana", "Suporte");
        assertThrows(IllegalArgumentException.class, () -> new Time("Azul", data, List.of(ana, outro)));
    }

    @Test
    void protegeAComposicaoContraAlteracoesExternas() {
        List<Integrante> entrada = new ArrayList<>(List.of(ana));
        Time time = new Time("Azul", data, entrada);
        entrada.clear();
        assertEquals(1, time.getComposicao().size());
        assertThrows(UnsupportedOperationException.class, () -> time.getComposicao().clear());
    }

    @Test
    void normalizaCamposERejeitaFuncaoEmBranco() {
        Integrante integrante = new Integrante(2, " Bia ", " Defesa ");
        assertEquals("Bia", integrante.getNome());
        assertEquals("Defesa", integrante.getFuncao());
        assertThrows(IllegalArgumentException.class, () -> new Integrante(2, "Bia", " "));
    }
    @Test
    void normalizaNomeDoClube() {
        assertEquals("Azul", new Time(" Azul ", data).getNomeDoClube());
    }

    @Test
    void rejeitaClubeEmBrancoOuNulo() {
        assertThrows(IllegalArgumentException.class, () -> new Time(" ", data));
        assertThrows(IllegalArgumentException.class, () -> new Time(null, data));
    }
}
