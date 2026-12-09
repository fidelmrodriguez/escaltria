package br.com.duxusdesafio.persistence;

import br.com.duxusdesafio.persistence.entity.ComposicaoTimeEntity;
import br.com.duxusdesafio.persistence.entity.IntegranteEntity;
import br.com.duxusdesafio.persistence.entity.TimeEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MapeamentoJpaTest {
    private static final LocalDate DATA = LocalDate.of(2026, 3, 1);

    @PersistenceContext
    private EntityManager em;

    @Test
    void persisteERecuperaEscalacaoCompletaComHomonimos() {
        var ana = cadastrarIntegrante("Ana", "Ataque");
        var outraAna = cadastrarIntegrante("Ana", "Defesa");
        var time = new TimeEntity(" Azul ", DATA, List.of(ana, outraAna));

        em.persist(time);
        em.flush();
        Long id = time.getId();
        assertNotNull(id);
        assertNotEquals(ana.getId(), outraAna.getId());

        // Limpa o contexto para provar que o grafo é reconstruído a partir do banco.
        em.clear();
        var recuperado = em.find(TimeEntity.class, id);
        assertEquals("Azul", recuperado.getNomeDoClube());
        assertEquals(DATA, recuperado.getData());
        var vinculos = recuperado.getComposicao();
        assertEquals(2, vinculos.size());
        assertEquals(List.of(ana.getId(), outraAna.getId()), vinculos.stream()
                .map(vinculo -> vinculo.getIntegrante().getId()).toList());
        assertEquals(List.of("Ataque", "Defesa"), vinculos.stream()
                .map(vinculo -> vinculo.getIntegrante().getFuncao()).toList());
        for (var vinculo : vinculos) {
            assertNotNull(vinculo.getId());
            assertEquals(id, vinculo.getTime().getId());
        }
        assertNotEquals(vinculos.get(0).getId(), vinculos.get(1).getId());
    }

    @Test
    void permiteReutilizarIntegranteEmDatasDiferentes() {
        var ana = cadastrarIntegrante("Ana", "Ataque");
        var primeiro = new TimeEntity("Azul", DATA, List.of(ana));
        var segundo = new TimeEntity("Verde", DATA.plusWeeks(1), List.of(ana));
        em.persist(primeiro);
        em.persist(segundo);
        em.flush();
        em.clear();

        assertEquals(ana.getId(), em.find(TimeEntity.class, primeiro.getId())
                .getComposicao().getFirst().getIntegrante().getId());
        assertEquals(ana.getId(), em.find(TimeEntity.class, segundo.getId())
                .getComposicao().getFirst().getIntegrante().getId());
    }

    @Test
    void excluiSomenteTimeEComposicaoPreservandoIntegranteCompartilhado() {
        var ana = cadastrarIntegrante("Ana", "Ataque");
        var primeiro = new TimeEntity("Azul", DATA, List.of(ana));
        var segundo = new TimeEntity("Verde", DATA.plusWeeks(1), List.of(ana));
        em.persist(primeiro);
        em.persist(segundo);
        em.flush();
        Long idVinculo = primeiro.getComposicao().getFirst().getId();

        em.remove(primeiro);
        em.flush();
        em.clear();

        assertNull(em.find(TimeEntity.class, primeiro.getId()));
        assertNull(em.find(ComposicaoTimeEntity.class, idVinculo));
        assertNotNull(em.find(IntegranteEntity.class, ana.getId()));
        assertEquals(ana.getId(), em.find(TimeEntity.class, segundo.getId())
                .getComposicao().getFirst().getIntegrante().getId());
    }

    @Test
    void rejeitaDuplicidadePorIdMesmoEntreInstanciasDistintas() {
        var ana = cadastrarIntegrante("Ana", "Ataque");
        em.flush();
        em.clear();
        var outraInstancia = em.find(IntegranteEntity.class, ana.getId());

        assertThrows(IllegalArgumentException.class,
                () -> new TimeEntity("Azul", DATA, List.of(ana, outraInstancia)));
    }

    @Test
    void protegeComposicaoContraAlteracoesExternas() {
        var ana = cadastrarIntegrante("Ana", "Ataque");
        var integrantes = new ArrayList<>(List.of(ana));
        var time = new TimeEntity("Azul", DATA, integrantes);
        integrantes.clear();

        assertEquals(1, time.getComposicao().size());
        assertThrows(UnsupportedOperationException.class, () -> time.getComposicao().clear());
    }

    private IntegranteEntity cadastrarIntegrante(String nome, String funcao) {
        var integrante = new IntegranteEntity(nome, funcao);
        em.persist(integrante);
        return integrante;
    }
}
