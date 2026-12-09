package br.com.duxusdesafio.web;

import br.com.duxusdesafio.service.TimeCadastroService;
import br.com.duxusdesafio.web.dto.TimeRequest;
import br.com.duxusdesafio.web.dto.TimeResponse;
import br.com.duxusdesafio.web.exception.ParametroInvalidoException;
import br.com.duxusdesafio.web.exception.RecursoNaoEncontradoException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.HashSet;
import java.util.List;

@RestController
@RequestMapping(TimeController.CAMINHO)
public class TimeController {
    static final String CAMINHO = "/api/v1/times";
    private final TimeCadastroService service;

    public TimeController(TimeCadastroService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<TimeResponse> cadastrar(@Valid @RequestBody TimeRequest dados,
                                                  HttpServletRequest requisicao) {
        if (new HashSet<>(dados.idsIntegrantes()).size() != dados.idsIntegrantes().size()) {
            throw new ParametroInvalidoException("Integrante repetido na escalação.");
        }
        var time = TimeResponse.de(service.cadastrar(dados.clube(), dados.data(), dados.idsIntegrantes()));
        return ResponseEntity.created(URI.create(requisicao.getContextPath() + CAMINHO + "/" + time.id())).body(time);
    }

    @GetMapping
    public List<TimeResponse> listar() {
        return service.listar().stream().map(TimeResponse::de).toList();
    }

    @GetMapping("/{id}")
    public TimeResponse buscar(@PathVariable("id") long id) {
        if (id <= 0) throw new ParametroInvalidoException("O ID deve ser positivo.");
        return service.buscar(id).map(TimeResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Escalação não encontrada."));
    }
}
