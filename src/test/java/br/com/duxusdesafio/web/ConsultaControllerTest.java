package br.com.duxusdesafio.web;

import br.com.duxusdesafio.model.*;
import br.com.duxusdesafio.persistence.HistoricoEscalacoes;
import br.com.duxusdesafio.service.ApiService;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.time.LocalDate;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ConsultaControllerTest {
    private static final String URL = "/api/v1/consultas/";
    private final HistoricoEscalacoes historico = mock(HistoricoEscalacoes.class);
    private MockMvc mvc;
    @BeforeEach void configurar() {
        mvc = MockMvcBuilders.standaloneSetup(new ConsultaController(new ApiService(), historico))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }
    private void dados() {
        var ana = new Integrante(1, "Ana", "Ataque");
        var bia = new Integrante(2, "Bia", "Defesa");
        when(historico.carregarTodos()).thenReturn(List.of(
                new Time("Azul", LocalDate.of(2026,3,1), List.of(ana,bia)),
                new Time("Azul", LocalDate.of(2026,3,8), List.of(bia,ana)),
                new Time("Verde", LocalDate.of(2026,3,15), List.of(ana))));
    }
    @Test void timeDaData() throws Exception {
        dados();
        mvc.perform(get(URL+"time-da-data").param("data","2026-03-01")).andExpect(status().isOk()).andExpect(jsonPath("$.clube").value("Azul"));
        verify(historico).carregarTodos();
    }
    @Test void integrante() throws Exception {
        dados();
        mvc.perform(get(URL+"integrante-mais-usado")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        verify(historico).carregarTodos();
    }
    @Test void composicao() throws Exception {
        dados();
        mvc.perform(get(URL+"integrantes-do-time-mais-recorrente")).andExpect(status().isOk()).andExpect(content().json("[\"Ana\",\"Bia\"]"));
        verify(historico).carregarTodos();
    }
    @Test void funcao() throws Exception {
        dados();
        mvc.perform(get(URL+"funcao-mais-recorrente")).andExpect(status().isOk()).andExpect(jsonPath("$['Função']").value("Ataque"));
        verify(historico).carregarTodos();
    }
    @Test void clube() throws Exception {
        dados();
        mvc.perform(get(URL+"clube-mais-recorrente")).andExpect(status().isOk()).andExpect(jsonPath("$.clube").value("Azul"));
        verify(historico).carregarTodos();
    }
    @Test void contagemClubes() throws Exception {
        dados();
        mvc.perform(get(URL+"contagem-de-clubes")).andExpect(status().isOk()).andExpect(jsonPath("$.Azul").value(2));
        verify(historico).carregarTodos();
    }
    @Test void contagemFuncoes() throws Exception {
        dados();
        mvc.perform(get(URL+"contagem-por-funcao")).andExpect(status().isOk()).andExpect(jsonPath("$.Ataque").value(3));
        verify(historico).carregarTodos();
    }
    @Test void limiteInicial() throws Exception {
        dados();
        mvc.perform(get(URL+"contagem-de-clubes").param("dataInicial","2026-03-15")).andExpect(status().isOk()).andExpect(content().json("{\"Verde\":1}"));
        verify(historico).carregarTodos();
    }
    @Test void limiteFinal() throws Exception {
        dados();
        mvc.perform(get(URL+"contagem-de-clubes").param("dataFinal","2026-03-01")).andExpect(status().isOk()).andExpect(content().json("{\"Azul\":1}"));
        verify(historico).carregarTodos();
    }
    @Test void dataAusente() throws Exception {
        
        mvc.perform(get(URL+"time-da-data")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("PARAMETRO_INVALIDO"));
        verifyNoInteractions(historico);
    }
    @Test void dataInvalida() throws Exception {
        
        mvc.perform(get(URL+"time-da-data").param("data","abc")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("PARAMETRO_INVALIDO"));
        verifyNoInteractions(historico);
    }
    @Test void intervaloInvertido() throws Exception {
        
        mvc.perform(get(URL+"contagem-de-clubes").param("dataInicial","2026-03-15").param("dataFinal","2026-03-01")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("PARAMETRO_INVALIDO"));
        verifyNoInteractions(historico);
    }
    @Test void semTime() throws Exception {
        when(historico.carregarTodos()).thenReturn(List.of());
        mvc.perform(get(URL+"time-da-data").param("data","2026-03-01")).andExpect(status().isNotFound()).andExpect(jsonPath("$.codigo").value("RECURSO_NAO_ENCONTRADO"));
        verify(historico).carregarTodos();
    }
    @Test void semIntegrante() throws Exception {
        when(historico.carregarTodos()).thenReturn(List.of());
        mvc.perform(get(URL+"integrante-mais-usado")).andExpect(status().isNotFound()).andExpect(jsonPath("$.codigo").value("RECURSO_NAO_ENCONTRADO"));
        verify(historico).carregarTodos();
    }
    @Test void semComposicao() throws Exception {
        when(historico.carregarTodos()).thenReturn(List.of());
        mvc.perform(get(URL+"integrantes-do-time-mais-recorrente")).andExpect(status().isOk()).andExpect(content().json("[]"));
        verify(historico).carregarTodos();
    }
    @Test void semContagem() throws Exception {
        when(historico.carregarTodos()).thenReturn(List.of());
        mvc.perform(get(URL+"contagem-por-funcao")).andExpect(status().isOk()).andExpect(content().json("{}"));
        verify(historico).carregarTodos();
    }
}
