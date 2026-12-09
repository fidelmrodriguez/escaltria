package br.com.duxusdesafio.web;

import br.com.duxusdesafio.service.IntegranteCadastroService;
import br.com.duxusdesafio.web.dto.IntegranteRequest;
import br.com.duxusdesafio.web.dto.IntegranteResponse;
import br.com.duxusdesafio.web.exception.ParametroInvalidoException;
import br.com.duxusdesafio.web.exception.RecursoNaoEncontradoException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(IntegranteController.CAMINHO)
public class IntegranteController {
    static final String CAMINHO = "/api/v1/integrantes";

    private final IntegranteCadastroService service;

    public IntegranteController(IntegranteCadastroService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<IntegranteResponse> cadastrar(@Valid @RequestBody IntegranteRequest dados,
                                                        HttpServletRequest requisicao) {
        var integrante = IntegranteResponse.de(service.cadastrar(dados.nome(), dados.funcao()));
        // URI relativa à origem, respeitando o contexto de implantação da aplicação.
        URI localizacao = URI.create(requisicao.getContextPath() + CAMINHO + "/" + integrante.id());
        return ResponseEntity.created(localizacao).body(integrante);
    }

    @GetMapping
    public List<IntegranteResponse> listar() {
        return service.listar().stream().map(IntegranteResponse::de).toList();
    }

    @GetMapping("/{id}")
    public IntegranteResponse buscar(@PathVariable("id") long id) {
        if (id <= 0) {
            throw new ParametroInvalidoException("O ID deve ser positivo.");
        }
        return service.buscar(id)
                .map(IntegranteResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Integrante não encontrado."));
    }
}
