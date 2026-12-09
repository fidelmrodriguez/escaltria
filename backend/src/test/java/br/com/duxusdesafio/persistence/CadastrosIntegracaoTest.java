package br.com.duxusdesafio.persistence;

import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.service.ApiService;
import br.com.duxusdesafio.service.IntegranteCadastroService;
import br.com.duxusdesafio.service.TimeCadastroService;
import br.com.duxusdesafio.service.exception.EscalacaoConflitoException;
import br.com.duxusdesafio.service.exception.IntegrantesNaoEncontradosException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exercita transações reais dos serviços, sem uma transação de teste externa
 * que pudesse mascarar problemas de commit ou de rollback.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:hsqldb:mem:escaltria-cadastro-test")
@ActiveProfiles("test")
class CadastrosIntegracaoTest {
    private static final LocalDate DATA = LocalDate.of(2026, 3, 1);

    @Autowired
    private IntegranteCadastroService integrantes;

    @Autowired
    private TimeCadastroService times;

    @Autowired
    private HistoricoEscalacoes historico;

    @Autowired
    private ApiService apiService;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private TransactionTemplate transacao;

    @AfterEach
    void limparBancoExclusivoDosTestesDeCadastro() {
        // O banco em memória desta classe é distinto do utilizado pelos demais testes.
        jdbc.update("DELETE FROM composicao_time");
        jdbc.update("DELETE FROM time_escalado");
        jdbc.update("DELETE FROM integrante");
    }

    @Test
    void cadastraEListaTimeCompletoAposCommit() {
        var ana = integrantes.cadastrar(" Ana ", " Ataque ");
        var bia = integrantes.cadastrar("Bia", "Defesa");

        var criado = times.cadastrar(" Azul ", DATA, List.of(bia.getId(), ana.getId()));

        assertTrue(criado.id() > 0);
        assertEquals("Azul", criado.clube());
        assertEquals(DATA, criado.data());

        // A listagem abre sua própria transação, após o cadastro ter sido confirmado.
        var recuperado = times.listar().getFirst();
        assertEquals(criado.id(), recuperado.id());
        assertEquals("Azul", recuperado.clube());
        assertEquals(DATA, recuperado.data());
        assertEquals(List.of(bia.getId(), ana.getId()),
                recuperado.integrantes().stream().map(Integrante::getId).toList());
        assertEquals(List.of("Defesa", "Ataque"),
                recuperado.integrantes().stream().map(Integrante::getFuncao).toList());
        assertEquals(2, integrantes.listar().size());
        assertEquals(2, vinculos().size());
    }

    @Test
    void preservaHomonimosComoIntegrantesDistintos() {
        var primeiro = integrantes.cadastrar("Ana", "Ataque");
        var segundo = integrantes.cadastrar("Ana", "Ataque");

        assertNotEquals(primeiro.getId(), segundo.getId());
        assertEquals(List.of(primeiro.getId(), segundo.getId()),
                integrantes.listar().stream().map(Integrante::getId).toList());

        var time = times.cadastrar("Azul", DATA, List.of(primeiro.getId(), segundo.getId()));
        assertEquals(2, time.integrantes().size());
        assertEquals(2, vinculos().size());
    }

    @Test
    void rejeitaIdsAusentesSemCriarTimeOuVinculos() {
        var ana = integrantes.cadastrar("Ana", "Ataque");

        var erro = assertThrows(IntegrantesNaoEncontradosException.class,
                () -> times.cadastrar("Azul", DATA, List.of(ana.getId(), Long.MAX_VALUE)));

        assertEquals(List.of(Long.MAX_VALUE), erro.getIds());
        assertTrue(times.listar().isEmpty());
        assertTrue(vinculos().isEmpty());
        assertEquals(1, integrantes.listar().size());
        assertNull(apiService.timeDaData(DATA, historico.carregarTodos()));
    }

    @Test
    void rejeitaIntegranteRepetidoSemGravacaoParcial() {
        var ana = integrantes.cadastrar("Ana", "Ataque");

        assertThrows(IllegalArgumentException.class,
                () -> times.cadastrar("Azul", DATA, List.of(ana.getId(), ana.getId())));

        assertTrue(times.listar().isEmpty());
        assertTrue(vinculos().isEmpty());
    }

    @Test
    void preservaEscalacaoOriginalAoRejeitarDataOcupada() {
        var ana = integrantes.cadastrar("Ana", "Ataque");
        var bia = integrantes.cadastrar("Bia", "Defesa");
        var original = times.cadastrar("Azul", DATA, List.of(ana.getId()));

        var erro = assertThrows(EscalacaoConflitoException.class,
                () -> times.cadastrar("Verde", DATA, List.of(bia.getId())));

        assertEquals(DATA, erro.getData());
        assertEquals(1, times.listar().size());
        var recuperado = times.listar().getFirst();
        assertEquals(original.id(), recuperado.id());
        assertEquals("Azul", recuperado.clube());
        assertEquals(List.of(ana.getId()),
                recuperado.integrantes().stream().map(Integrante::getId).toList());
        assertEquals(1, vinculos().size());
    }

    @Test
    void reverteTimeEVinculosQuandoOcorreFalhaDeIntegridadeAposFlush() {
        var ana = integrantes.cadastrar("Ana", "Ataque");

        // O cadastro participa da transação externa. Forçamos uma falha real no banco
        // após o flush, quando o time e o primeiro vínculo já foram inseridos.
        assertThrows(DataIntegrityViolationException.class, () -> transacao.executeWithoutResult(status -> {
            var criado = times.cadastrar("Azul", DATA, List.of(ana.getId()));
            assertEquals(1, vinculos().size());
            jdbc.update("INSERT INTO composicao_time (id_time, id_integrante) VALUES (?, ?)",
                    criado.id(), ana.getId());
        }));

        // Leituras em novas transações comprovam que não houve gravação parcial.
        assertTrue(times.listar().isEmpty());
        assertTrue(vinculos().isEmpty());
        assertEquals(List.of(ana.getId()),
                integrantes.listar().stream().map(Integrante::getId).toList());

        // A data continua disponível e o integrante pode ser reutilizado.
        var nova = times.cadastrar("Verde", DATA, List.of(ana.getId()));
        assertEquals("Verde", nova.clube());
        assertEquals(1, vinculos().size());
    }

    @Test
    void integraCadastrosConfirmadosAoHistoricoDeAnalise() {
        var ana = integrantes.cadastrar("Ana", "Ataque");
        var bia = integrantes.cadastrar("Bia", "Defesa");
        times.cadastrar("Azul", DATA.plusWeeks(1), List.of(ana.getId(), bia.getId()));
        times.cadastrar("Azul", DATA, List.of(bia.getId(), ana.getId()));

        var dados = historico.carregarTodos();
        assertEquals(List.of(DATA, DATA.plusWeeks(1)),
                dados.stream().map(time -> time.getData()).toList());
        assertEquals(List.of("Ana", "Bia"),
                apiService.integrantesDoTimeMaisRecorrente(null, null, dados));
        assertEquals(ana.getId(), apiService.integranteMaisUsado(null, null, dados).getId());
        assertEquals(4, vinculos().size());
    }

    private List<Long> vinculos() {
        return jdbc.queryForList("SELECT id FROM composicao_time", Long.class);
    }
}
