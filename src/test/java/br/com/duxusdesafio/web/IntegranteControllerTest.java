package br.com.duxusdesafio.web;

import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.service.IntegranteCadastroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class IntegranteControllerTest {
    private static final String CAMINHO = "/api/v1/integrantes";

    @Mock
    private IntegranteCadastroService service;

    private MockMvc mvc;

    @BeforeEach
    void configurarMvc() {
        mvc = MockMvcBuilders.standaloneSetup(new IntegranteController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void cadastraComStatusCreatedLocalizacaoERepresentacaoPublica() throws Exception {
        when(service.cadastrar("Ana", "Ataque")).thenReturn(new Integrante(42, "Ana", "Ataque"));

        mvc.perform(post(CAMINHO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":" Ana ","funcao":" Ataque "}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", CAMINHO + "/42"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.nome").value("Ana"))
                .andExpect(jsonPath("$.funcao").value("Ataque"));

        verify(service).cadastrar("Ana", "Ataque");
    }

    @Test
    void localizacaoRespeitaContextoDaAplicacao() throws Exception {
        when(service.cadastrar("Ana", "Ataque")).thenReturn(new Integrante(42, "Ana", "Ataque"));

        mvc.perform(post("/escaltria" + CAMINHO).contextPath("/escaltria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Ana","funcao":"Ataque"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/escaltria" + CAMINHO + "/42"));
    }

    @Test
    void listaIntegrantesPreservandoHomonimosEOrdem() throws Exception {
        when(service.listar()).thenReturn(List.of(
                new Integrante(1, "Ana", "Ataque"), new Integrante(2, "Ana", "Defesa")));

        mvc.perform(get(CAMINHO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Ana"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].nome").value("Ana"))
                .andExpect(jsonPath("$[1].funcao").value("Defesa"));
    }

    @Test
    void listaVaziaRetornaArrayVazio() throws Exception {
        when(service.listar()).thenReturn(List.of());

        mvc.perform(get(CAMINHO))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void buscaIntegranteExistente() throws Exception {
        when(service.buscar(42)).thenReturn(Optional.of(new Integrante(42, "Ana", "Ataque")));

        mvc.perform(get(CAMINHO + "/42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.nome").value("Ana"))
                .andExpect(jsonPath("$.funcao").value("Ataque"));
    }

    @Test
    void integranteInexistenteRetornaNotFound() throws Exception {
        when(service.buscar(42)).thenReturn(Optional.empty());

        mvc.perform(get(CAMINHO + "/42"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.codigo").value("RECURSO_NAO_ENCONTRADO"))
                .andExpect(jsonPath("$.instance").value(CAMINHO + "/42"));
    }

    @Test
    void rejeitaIdNaoPositivoSemConsultarServico() throws Exception {
        mvc.perform(get(CAMINHO + "/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("PARAMETRO_INVALIDO"));

        verifyNoInteractions(service);
    }

    @Test
    void rejeitaIdComFormatoInvalido() throws Exception {
        mvc.perform(get(CAMINHO + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("PARAMETRO_INVALIDO"));

        verifyNoInteractions(service);
    }

    @Test
    void rejeitaCamposAusentesOuEmBrancoComDetalhesPorCampo() throws Exception {
        mvc.perform(post(CAMINHO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"))
                .andExpect(jsonPath("$.campos.nome").value("Informe o nome."))
                .andExpect(jsonPath("$.campos.funcao").value("Informe a função."));

        verifyNoInteractions(service);
    }

    @Test
    void rejeitaTextosAcimaDosLimites() throws Exception {
        mvc.perform(post(CAMINHO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"%s","funcao":"%s"}
                                """.formatted("a".repeat(121), "b".repeat(81))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"))
                .andExpect(jsonPath("$.campos.nome").value("O nome deve ter até 120 caracteres."))
                .andExpect(jsonPath("$.campos.funcao").value("A função deve ter até 80 caracteres."));

        verifyNoInteractions(service);
    }

    @Test
    void aceitaLimitesExatosAposNormalizacao() throws Exception {
        String nome = "a".repeat(120);
        String funcao = "b".repeat(80);
        when(service.cadastrar(nome, funcao)).thenReturn(new Integrante(1, nome, funcao));

        mvc.perform(post(CAMINHO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":" %s ","funcao":" %s "}
                                """.formatted(nome, funcao)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value(nome))
                .andExpect(jsonPath("$.funcao").value(funcao));
    }

    @Test
    void rejeitaJsonMalformadoSemExporDetalhesInternos() throws Exception {
        mvc.perform(post(CAMINHO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("CORPO_INVALIDO"))
                .andExpect(jsonPath("$.detail").value("Informe um corpo JSON válido."));

        verifyNoInteractions(service);
    }

    @Test
    void rejeitaCorpoAusente() throws Exception {
        mvc.perform(post(CAMINHO).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("CORPO_INVALIDO"));

        verifyNoInteractions(service);
    }
}
