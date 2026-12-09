package br.com.duxusdesafio.persistence;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.sql.Statement;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MigracaoBancoTest {
    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Flyway flyway;

    @Test
    void registraMigracaoInicialNoHistorico() {
        assertTrue(Arrays.stream(flyway.info().applied())
                .anyMatch(migracao -> migracao.getVersion() != null
                        && "1".equals(migracao.getVersion().getVersion())));
    }

    @Test
    void permiteHomonimosEComposicaoComIdentificadoresGerados() {
        long primeiro = integrante("Ana");
        long segundo = integrante("Ana");
        long time = time("2026-03-01");

        assertTrue(primeiro > 0 && segundo > 0 && primeiro != segundo && time > 0);
        vincular(time, primeiro);
        vincular(time, segundo);

        assertEquals(2, jdbc.queryForList(
                "SELECT id_integrante FROM composicao_time WHERE id_time = ?", Long.class, time).size());
    }

    @Test
    void impedeDuasEscalacoesNaMesmaData() {
        time("2026-03-01");
        assertThrows(DataIntegrityViolationException.class, () -> time("2026-03-01"));
    }

    @Test
    void impedeIntegranteDuplicadoNaMesmaEscalacao() {
        long integrante = integrante("Ana");
        long time = time("2026-03-01");
        vincular(time, integrante);
        assertThrows(DataIntegrityViolationException.class, () -> vincular(time, integrante));
    }

    @Test
    void impedeVinculoComTimeInexistente() {
        long integrante = integrante("Ana");
        assertThrows(DataIntegrityViolationException.class, () -> vincular(Long.MAX_VALUE, integrante));
    }

    @Test
    void impedeVinculoComIntegranteInexistente() {
        long time = time("2026-03-01");
        assertThrows(DataIntegrityViolationException.class, () -> vincular(time, Long.MAX_VALUE));
    }

    @Test
    void impedeNomeEmBrancoNoBanco() {
        assertThrows(DataIntegrityViolationException.class,
                () -> jdbc.update("INSERT INTO integrante (nome, funcao) VALUES (?, ?)", "   ", "Ataque"));
    }

    @Test
    void excluiComposicoesAoRemoverTimeSemExcluirIntegrantes() {
        long integrante = integrante("Ana");
        long time = time("2026-03-01");
        vincular(time, integrante);

        jdbc.update("DELETE FROM time_escalado WHERE id = ?", time);

        assertTrue(jdbc.queryForList("SELECT id FROM composicao_time WHERE id_time = ?", Long.class, time).isEmpty());
        assertEquals(integrante, jdbc.queryForObject("SELECT id FROM integrante WHERE id = ?", Long.class, integrante).longValue());
    }

    private long integrante(String nome) {
        // JDBC devolve a chave gerada, inclusive quando existem homônimos.
        var chave = new GeneratedKeyHolder();
        jdbc.update(conexao -> {
            var comando = conexao.prepareStatement(
                    "INSERT INTO integrante (nome, funcao) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
            comando.setString(1, nome);
            comando.setString(2, "Ataque");
            return comando;
        }, chave);
        return chave.getKey().longValue();
    }

    private long time(String data) {
        jdbc.update("INSERT INTO time_escalado (nome_do_clube, data) VALUES (?, ?)", "Azul", Date.valueOf(data));
        return jdbc.queryForObject("SELECT id FROM time_escalado WHERE data = ?", Long.class, Date.valueOf(data));
    }

    private void vincular(long time, long integrante) {
        jdbc.update("INSERT INTO composicao_time (id_time, id_integrante) VALUES (?, ?)", time, integrante);
    }
}
