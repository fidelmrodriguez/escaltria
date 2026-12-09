package br.com.duxusdesafio.web;

import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.service.*;
import br.com.duxusdesafio.service.exception.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.time.LocalDate;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TimeControllerTest {
    private static final String URL = "/api/v1/times";
    private static final LocalDate DATA = LocalDate.of(2026, 3, 1);
    private static final String JSON = """
            {"clube":" Azul ","data":"2026-03-01","idsIntegrantes":[2,1]}
            """;
    @Mock TimeCadastroService service;
    MockMvc mvc;
    @BeforeEach void configurar() {
        mvc = MockMvcBuilders.standaloneSetup(new TimeController(service))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }
    private EscalacaoRegistrada time() {
        return new EscalacaoRegistrada(42, "Azul", DATA, List.of(
                new Integrante(2,"Ana","Defesa"), new Integrante(1,"Ana","Ataque")));
    }
    @Test void cadastra() throws Exception {
        when(service.cadastrar("Azul", DATA, List.of(2L,1L))).thenReturn(time());
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isCreated()).andExpect(header().string("Location", URL+"/42"))
                .andExpect(jsonPath("$.id").value(42)).andExpect(jsonPath("$.clube").value("Azul"))
                .andExpect(jsonPath("$.data").value("2026-03-01"))
                .andExpect(jsonPath("$.integrantes[0].id").value(2))
                .andExpect(jsonPath("$.integrantes[1].id").value(1));
        verify(service).cadastrar("Azul", DATA, List.of(2L,1L));
    }
    @Test void lista() throws Exception {
        when(service.listar()).thenReturn(List.of(time()));
        mvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(42));
    }
    @Test void listaVazia() throws Exception {
        when(service.listar()).thenReturn(List.of());
        mvc.perform(get(URL)).andExpect(status().isOk()).andExpect(content().json("[]"));
    }
    @Test void busca() throws Exception {
        when(service.buscar(42)).thenReturn(Optional.of(time()));
        mvc.perform(get(URL+"/42")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(42));
    }
    @Test void inexistente() throws Exception {
        when(service.buscar(42)).thenReturn(Optional.empty());
        mvc.perform(get(URL+"/42")).andExpect(status().isNotFound());
    }
    @Test void idInvalido() throws Exception {
        mvc.perform(get(URL+"/0")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
    @Test void camposAusentes() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("VALIDACAO"));
        verifyNoInteractions(service);
    }
    @Test void listaVaziaInvalida() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON.replace("[2,1]","[]")))
                .andExpect(status().isBadRequest()); verifyNoInteractions(service);
    }
    @Test void idNuloOuNegativo() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON.replace("[2,1]","[null,-1]")))
                .andExpect(status().isBadRequest()); verifyNoInteractions(service);
    }
    @Test void duplicidade() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON.replace("[2,1]","[2,2]")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("PARAMETRO_INVALIDO"));
        verifyNoInteractions(service);
    }
    @Test void dataInvalida() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON.replace("2026-03-01","2026-99-99")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("CORPO_INVALIDO"));
        verifyNoInteractions(service);
    }
    @Test void conflito() throws Exception {
        when(service.cadastrar("Azul", DATA, List.of(2L,1L))).thenThrow(new EscalacaoConflitoException(DATA));
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.codigo").value("ESCALACAO_CONFLITO"));
    }
    @Test void integrantesAusentes() throws Exception {
        when(service.cadastrar("Azul", DATA, List.of(2L,1L))).thenThrow(new IntegrantesNaoEncontradosException(List.of(2L)));
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().is(422)).andExpect(jsonPath("$.codigo").value("INTEGRANTES_NAO_ENCONTRADOS"))
                .andExpect(jsonPath("$.ids[0]").value(2));
    }
}
