package br.com.duxusdesafio.persistence.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EntidadesTest {
    private static final LocalDate DATA = LocalDate.of(2026, 3, 1);

    @Test
    void normalizaTextosSemAlterarMaiusculasOuAcentos() {
        var integrante = new IntegranteEntity("  Ana  ", "  Meio-campo  ");

        assertNull(integrante.getId());
        assertEquals("Ana", integrante.getNome());
        assertEquals("Meio-campo", integrante.getFuncao());
    }

    @Test
    void rejeitaNomeAusenteOuEmBranco() {
        assertThrows(IllegalArgumentException.class, () -> new IntegranteEntity(null, "Ataque"));
        assertThrows(IllegalArgumentException.class, () -> new IntegranteEntity("  ", "Ataque"));
    }

    @Test
    void rejeitaFuncaoAusenteOuEmBranco() {
        assertThrows(IllegalArgumentException.class, () -> new IntegranteEntity("Ana", null));
        assertThrows(IllegalArgumentException.class, () -> new IntegranteEntity("Ana", "\t"));
    }

    @Test
    void validaLimitesDosCamposDeTextoAposNormalizacao() {
        var integrante = new IntegranteEntity(" " + "a".repeat(120) + " ", "b".repeat(80));

        assertEquals(120, integrante.getNome().length());
        assertEquals(80, integrante.getFuncao().length());
        assertThrows(IllegalArgumentException.class,
                () -> new IntegranteEntity("a".repeat(121), "Ataque"));
        assertThrows(IllegalArgumentException.class,
                () -> new IntegranteEntity("Ana", "b".repeat(81)));
    }

    @Test
    void rejeitaClubeInvalidoOuDataAusente() {
        assertThrows(IllegalArgumentException.class, () -> new TimeEntity(null, DATA, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new TimeEntity(" ", DATA, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new TimeEntity("a".repeat(121), DATA, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new TimeEntity("Azul", null, List.of()));
    }

    @Test
    void rejeitaEscalacaoSemIntegrantes() {
        assertThrows(IllegalArgumentException.class, () -> new TimeEntity("Azul", DATA, null));
        assertThrows(IllegalArgumentException.class, () -> new TimeEntity("Azul", DATA, List.of()));
    }

    @Test
    void rejeitaIntegranteNuloOuAindaNaoCadastrado() {
        assertThrows(IllegalArgumentException.class,
                () -> new TimeEntity("Azul", DATA, Collections.singletonList(null)));
        assertThrows(IllegalArgumentException.class,
                () -> new TimeEntity("Azul", DATA, List.of(new IntegranteEntity("Ana", "Ataque"))));
    }
}
