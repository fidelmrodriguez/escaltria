package br.com.duxusdesafio.web;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:hsqldb:mem:escaltria-api-test")
@ActiveProfiles("test")
class ApiDocumentacaoTest {

    @Autowired WebApplicationContext contexto;
    @Autowired @Qualifier("requestMappingHandlerMapping")
    RequestMappingHandlerMapping mapeamentos;
    private MockMvc mvc;

    @BeforeEach
    void configurar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void publicaContratoOpenApi() throws Exception {
        String contrato = mvc.perform(get("/openapi.json"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.openapi").value("3.0.3"))
                .andExpect(jsonPath("$.info.title").value("Escaltria API"))
                .andExpect(jsonPath("$.components.schemas.ContagemResponse.additionalProperties.type").value("integer"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String tipoFuncao = JsonPath.read(contrato, "$.components.schemas.FuncaoResponse.properties['Função'].type");
        assertEquals("string", tipoFuncao);
    }

    /** Detecta inclusão, remoção ou alteração de rota/verbo sem atualização do contrato. */
    @Test
    void contratoCorrespondeAosMapeamentosReais() throws Exception {
        String contrato = mvc.perform(get("/openapi.json"))
                .andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        Map<String, Map<String, Object>> caminhos = JsonPath.read(contrato, "$.paths");
        Set<String> documentados = new HashSet<>();
        caminhos.forEach((caminho, operacoes) -> operacoes.keySet().forEach(metodo ->
                documentados.add(metodo.toUpperCase(Locale.ROOT) + " " + caminho)));

        Set<String> reais = new HashSet<>();
        mapeamentos.getHandlerMethods().keySet().forEach(mapeamento ->
                mapeamento.getPatternValues().stream()
                        .filter(caminho -> caminho.startsWith("/api/v1/"))
                        .forEach(caminho -> mapeamento.getMethodsCondition().getMethods()
                                .forEach(metodo -> reais.add(metodo.name() + " " + caminho))));

        assertEquals(17, documentados.size());
        assertEquals(reais, documentados);
    }

    @Test
    void disponibilizaInterfaceERecursosLocaisDoSwagger() throws Exception {
        mvc.perform(get("/api-docs/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SwaggerUIBundle")))
                .andExpect(content().string(containsString("../openapi.json")));
        mvc.perform(get("/webjars/swagger-ui/5.36.0/swagger-ui.css"))
                .andExpect(status().isOk());
        mvc.perform(get("/webjars/swagger-ui/5.36.0/swagger-ui-bundle.js"))
                .andExpect(status().isOk());
    }
}
