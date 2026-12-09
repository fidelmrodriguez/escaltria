package br.com.duxusdesafio.persistence;

import br.com.duxusdesafio.model.ComposicaoTime;
import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.model.Time;
import br.com.duxusdesafio.persistence.entity.IntegranteEntity;
import br.com.duxusdesafio.persistence.entity.TimeEntity;
import br.com.duxusdesafio.persistence.repository.IntegranteRepository;
import br.com.duxusdesafio.persistence.repository.TimeRepository;
import br.com.duxusdesafio.service.ApiService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RepositoriosJpaTest {
    private static final LocalDate INICIO = LocalDate.of(2026, 3, 1);

    @Autowired
    private IntegranteRepository integranteRepository;

    @Autowired
    private TimeRepository timeRepository;

    @Autowired
    private HistoricoEscalacoes historico;

    @Autowired
    private ApiService apiService;

    @PersistenceContext
    private EntityManager em;

    @Test
    void listaIntegrantesPorNomeEIdSemPerderHomonimos() {
        var bia = integrante("Bia", "Suporte");
        var ana = integrante("Ana", "Ataque");
        var outraAna = integrante("Ana", "Defesa");
        liberarContexto();

        var encontrados = integranteRepository.findAllByOrderByNomeAscIdAsc();

        assertEquals(List.of(ana.getId(), outraAna.getId(), bia.getId()),
                encontrados.stream().map(IntegranteEntity::getId).toList());
        assertEquals(List.of("Ataque", "Defesa", "Suporte"),
                encontrados.stream().map(IntegranteEntity::getFuncao).toList());
        assertNotEquals(ana.getId(), outraAna.getId());
    }

    @Test
    void verificaExistenciaDeEscalacaoPelaDataExata() {
        var ana = integrante("Ana", "Ataque");
        timeRepository.save(new TimeEntity("Azul", INICIO, List.of(ana)));
        liberarContexto();

        assertTrue(timeRepository.existsByData(INICIO));
        assertFalse(timeRepository.existsByData(INICIO.plusDays(1)));
    }

    @Test
    void carregaGrafoCompletoEmUmaConsultaSemNMaisUm() {
        var ana = integrante("Ana", "Ataque");
        var bia = integrante("Bia", "Suporte");
        var caio = integrante("Caio", "Defesa");
        timeRepository.save(new TimeEntity("Verde", INICIO.plusWeeks(2), List.of(ana, caio)));
        timeRepository.save(new TimeEntity("Azul", INICIO, List.of(bia, ana)));
        timeRepository.save(new TimeEntity("Azul", INICIO.plusWeeks(1), List.of(ana, bia)));
        liberarContexto();

        var estatisticas = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        boolean estavaHabilitada = estatisticas.isStatisticsEnabled();
        estatisticas.setStatisticsEnabled(true);
        try {
            long antes = estatisticas.getPrepareStatementCount();
            List<Time> times = historico.carregarTodos();
            long depois = estatisticas.getPrepareStatementCount();

            // Mede somente a leitura, sem os INSERTs da preparação do cenário.
            assertEquals(1L, depois - antes);
            assertEquals(List.of(INICIO, INICIO.plusWeeks(1), INICIO.plusWeeks(2)),
                    times.stream().map(Time::getData).toList());
            assertEquals(List.of(2, 2, 2),
                    times.stream().map(time -> time.getComposicao().size()).toList());

            // Sem entidades gerenciadas, o histórico retorna somente objetos de domínio.
            em.clear();
            assertEquals(List.of("Suporte", "Ataque"), times.getFirst().getComposicao().stream()
                    .map(ComposicaoTime::getIntegrante).map(Integrante::getFuncao).toList());
            assertEquals(depois, estatisticas.getPrepareStatementCount());
            assertThrows(UnsupportedOperationException.class, times::clear);
        } finally {
            estatisticas.setStatisticsEnabled(estavaHabilitada);
        }
    }

    @Test
    void executaAsSeteConsultasEmJavaSobreDadosPersistidos() {
        var ana = integrante("Ana", "Ataque");
        var bia = integrante("Bia", "Suporte");
        var caio = integrante("Caio", "Ataque");
        timeRepository.save(new TimeEntity("Azul", INICIO, List.of(bia, ana)));
        timeRepository.save(new TimeEntity("Azul", INICIO.plusWeeks(1), List.of(ana, bia)));
        timeRepository.save(new TimeEntity("Verde", INICIO.plusWeeks(2), List.of(ana, caio)));
        timeRepository.save(new TimeEntity("Verde", INICIO.plusWeeks(3), List.of(caio)));
        liberarContexto();

        List<Time> times = historico.carregarTodos();
        em.clear();
        LocalDate fim = INICIO.plusWeeks(2);

        Time encontrado = apiService.timeDaData(INICIO, times);
        assertEquals("Azul", encontrado.getNomeDoClube());
        assertEquals(List.of(bia.getId().longValue(), ana.getId().longValue()),
                encontrado.getComposicao().stream().map(ComposicaoTime::getIntegrante)
                        .map(Integrante::getId).toList());
        assertEquals(ana.getId().longValue(), apiService.integranteMaisUsado(INICIO, fim, times).getId());
        assertEquals(List.of("Ana", "Bia"), apiService.integrantesDoTimeMaisRecorrente(INICIO, fim, times));
        assertEquals("Ataque", apiService.funcaoMaisRecorrente(INICIO, fim, times));
        assertEquals("Azul", apiService.clubeMaisRecorrente(INICIO, fim, times));
        assertEquals(Map.of("Azul", 2L, "Verde", 1L),
                apiService.contagemDeClubesNoPeriodo(INICIO, fim, times));
        assertEquals(Map.of("Ataque", 4L, "Suporte", 2L),
                apiService.contagemPorFuncao(INICIO, fim, times));
    }

    @Test
    void retornaHistoricoVazioQuandoNaoExistemEscalacoes() {
        assertTrue(historico.carregarTodos().isEmpty());
        assertNull(apiService.timeDaData(INICIO, historico.carregarTodos()));
    }

    private IntegranteEntity integrante(String nome, String funcao) {
        return integranteRepository.save(new IntegranteEntity(nome, funcao));
    }

    private void liberarContexto() {
        // Garante que os repositórios precisam consultar o banco, não o cache de primeiro nível.
        em.flush();
        em.clear();
    }
}
