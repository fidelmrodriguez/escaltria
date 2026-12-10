package br.com.duxusdesafio.web;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Exercita o contexto MVC real e transações de produção em banco exclusivo de teste. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:hsqldb:mem:escaltria-api-test")
@ActiveProfiles("test")
class ApiIntegracaoTest {
    private static final String BASE = "/api/v1/";
    @Autowired WebApplicationContext contexto;
    @Autowired JdbcTemplate jdbc;
    private MockMvc mvc;

    @BeforeEach void configurar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @AfterEach void limpar() {
        jdbc.update("DELETE FROM composicao_time");
        jdbc.update("DELETE FROM time_escalado");
        jdbc.update("DELETE FROM integrante");
    }

    private long integrante(String nome, String funcao) throws Exception {
        String local = mvc.perform(post(BASE + "integrantes").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"" + nome + "\",\"funcao\":\"" + funcao + "\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
        assertNotNull(local);
        mvc.perform(get(local)).andExpect(status().isOk()).andExpect(jsonPath("$.nome").value(nome));
        return Long.parseLong(local.substring(local.lastIndexOf('/') + 1));
    }

    private String corpo(String clube, String data, long... ids) {
        return "{\"clube\":\"" + clube + "\",\"data\":\"" + data + "\",\"idsIntegrantes\":"
                + java.util.Arrays.toString(ids) + "}";
    }

    private void time(String clube, String data, long... ids) throws Exception {
        String local = mvc.perform(post(BASE + "times").contentType(MediaType.APPLICATION_JSON)
                .content(corpo(clube, data, ids))).andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
        assertNotNull(local);
        mvc.perform(get(local)).andExpect(status().isOk()).andExpect(jsonPath("$.clube").value(clube))
                .andExpect(jsonPath("$.integrantes.length()").value(ids.length));
    }

    @Test void fluxoCompletoDasSeteConsultas() throws Exception {
        long ana = integrante("Ana", "Ataque");
        long bia = integrante("Bia", "Defesa");
        time("Azul", "2026-03-01", ana, bia);
        time("Azul", "2026-03-08", bia, ana);
        time("Verde", "2026-03-15", ana);
        mvc.perform(get(BASE + "integrantes")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get(BASE + "times")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3));
        mvc.perform(get(BASE + "consultas/time-da-data").param("data", "2026-03-01"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.clube").value("Azul"))
                .andExpect(jsonPath("$.integrantes.length()").value(2));
        mvc.perform(get(BASE + "consultas/integrante-mais-usado")).andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana"));
        mvc.perform(get(BASE + "consultas/integrantes-do-time-mais-recorrente")).andExpect(status().isOk())
                .andExpect(content().json("[\"Ana\",\"Bia\"]"));
        mvc.perform(get(BASE + "consultas/funcao-mais-recorrente")).andExpect(status().isOk())
                .andExpect(jsonPath("$['Função']").value("Ataque"));
        mvc.perform(get(BASE + "consultas/clube-mais-recorrente")).andExpect(status().isOk())
                .andExpect(jsonPath("$.clube").value("Azul"));
        mvc.perform(get(BASE + "consultas/contagem-de-clubes")).andExpect(status().isOk())
                .andExpect(content().json("{\"Azul\":2,\"Verde\":1}"));
        mvc.perform(get(BASE + "consultas/contagem-por-funcao")).andExpect(status().isOk())
                .andExpect(content().json("{\"Ataque\":3,\"Defesa\":2}"));
        mvc.perform(get(BASE + "consultas/contagem-de-clubes").param("dataInicial", "2026-03-08")
                .param("dataFinal", "2026-03-08")).andExpect(status().isOk())
                .andExpect(content().json("{\"Azul\":1}"));
    }

    @Test void integranteInexistenteNaoPersisteEscalacaoParcial() throws Exception {
        long ana = integrante("Ana", "Ataque");
        mvc.perform(post(BASE + "times").contentType(MediaType.APPLICATION_JSON)
                .content(corpo("Azul", "2026-03-01", ana, Long.MAX_VALUE)))
                .andExpect(status().is(422)).andExpect(jsonPath("$.codigo").value("INTEGRANTES_NAO_ENCONTRADOS"));
        assertEquals(0L, jdbc.queryForObject("SELECT COUNT(*) FROM time_escalado", Long.class).longValue());
        assertEquals(0L, jdbc.queryForObject("SELECT COUNT(*) FROM composicao_time", Long.class).longValue());
        time("Azul", "2026-03-01", ana);
    }

    @Test void conflitoPreservaEscalacaoOriginal() throws Exception {
        long ana = integrante("Ana", "Ataque");
        time("Azul", "2026-03-01", ana);
        mvc.perform(post(BASE + "times").contentType(MediaType.APPLICATION_JSON)
                .content(corpo("Verde", "2026-03-01", ana)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.codigo").value("ESCALACAO_CONFLITO"));
        mvc.perform(get(BASE + "times")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].clube").value("Azul"));
    }

    @Test void validacaoNaoGravaIntegrante() throws Exception {
        mvc.perform(post(BASE + "integrantes").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"\",\"funcao\":\"Ataque\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("VALIDACAO"));
        mvc.perform(get(BASE + "integrantes")).andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test void historicoVazioRespeitaContratos() throws Exception {
        mvc.perform(get(BASE + "consultas/time-da-data").param("data", "2026-03-01"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.codigo").value("RECURSO_NAO_ENCONTRADO"));
        mvc.perform(get(BASE + "consultas/contagem-de-clubes")).andExpect(status().isOk()).andExpect(content().json("{}"));
        mvc.perform(get(BASE + "consultas/integrantes-do-time-mais-recorrente"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
    }
    @Test void exclusoesPreservamIntegridade() throws Exception {
        long ana = integrante("Ana", "Ataque");
        long bia = integrante("Bia", "Defesa");
        time("Azul", "2026-03-01", ana);
        time("Azul", "2026-03-08", ana);
        time("Verde", "2026-03-15", ana);
        mvc.perform(delete(BASE + "integrantes/" + ana)).andExpect(status().isConflict());
        mvc.perform(delete(BASE + "integrantes/" + bia)).andExpect(status().isNoContent());
        mvc.perform(delete(BASE + "clubes").param("nome", "Azul")).andExpect(status().isNotFound());
        mvc.perform(get(BASE + "times")).andExpect(jsonPath("$.length()").value(3));
        long id = jdbc.queryForObject("SELECT id FROM time_escalado WHERE data = DATE '2026-03-01'", Long.class);
        mvc.perform(delete(BASE + "times/" + id)).andExpect(status().isNoContent());
        mvc.perform(delete(BASE + "times/" + id)).andExpect(status().isNotFound());
        mvc.perform(get(BASE + "times")).andExpect(jsonPath("$.length()").value(2));
        for (Long restante : jdbc.queryForList("SELECT id FROM time_escalado", Long.class)) {
            mvc.perform(delete(BASE + "times/" + restante)).andExpect(status().isNoContent());
        }
        mvc.perform(delete(BASE + "integrantes/" + ana)).andExpect(status().isNoContent());
    }

    @Test void limpezaGeralPreservaEstrutura() throws Exception {
        long ana = integrante("Ana", "Ataque");
        time("Azul", "2026-03-01", ana);
        mvc.perform(delete(BASE + "dados")).andExpect(status().isNoContent());
        for (String tabela : java.util.List.of("composicao_time", "time_escalado", "integrante")) {
            assertEquals(0L, jdbc.queryForObject("SELECT COUNT(*) FROM " + tabela, Long.class).longValue());
        }
        mvc.perform(delete(BASE + "dados")).andExpect(status().isNoContent());
        long novo = integrante("Novo", "Defesa");
        time("Verde", "2026-03-01", novo);
    }
}
