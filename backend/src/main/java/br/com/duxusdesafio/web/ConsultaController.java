package br.com.duxusdesafio.web;

import br.com.duxusdesafio.model.Time;
import br.com.duxusdesafio.persistence.HistoricoEscalacoes;
import br.com.duxusdesafio.service.ApiService;
import br.com.duxusdesafio.web.dto.*;
import br.com.duxusdesafio.web.exception.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/consultas")
public class ConsultaController {
    private final ApiService api;
    private final HistoricoEscalacoes historico;

    public ConsultaController(ApiService api, HistoricoEscalacoes historico) {
        this.api = api;
        this.historico = historico;
    }

    @GetMapping("/time-da-data")
    public TimeConsultaResponse timeDaData(@RequestParam("data") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        if (data == null) throw new ParametroInvalidoException("Informe a data.");
        return TimeConsultaResponse.de(exigirResultado(api.timeDaData(data, historico.carregarTodos())));
    }

    @GetMapping("/integrante-mais-usado")
    public IntegranteResponse integranteMaisUsado(
            @RequestParam(name = "dataInicial", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(name = "dataFinal", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        var resultado = api.integranteMaisUsado(inicio, fim, carregarPeriodo(inicio, fim));
        return IntegranteResponse.de(exigirResultado(resultado));
    }

    @GetMapping("/integrantes-do-time-mais-recorrente")
    public List<String> integrantesDoTimeMaisRecorrente(
            @RequestParam(name = "dataInicial", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(name = "dataFinal", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        var resultado = api.integrantesDoTimeMaisRecorrente(inicio, fim, carregarPeriodo(inicio, fim));
        return resultado;
    }

    @GetMapping("/funcao-mais-recorrente")
    public Map<String, String> funcaoMaisRecorrente(
            @RequestParam(name = "dataInicial", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(name = "dataFinal", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        var resultado = api.funcaoMaisRecorrente(inicio, fim, carregarPeriodo(inicio, fim));
        return Map.of("Função", exigirResultado(resultado));
    }

    @GetMapping("/clube-mais-recorrente")
    public Map<String, String> clubeMaisRecorrente(
            @RequestParam(name = "dataInicial", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(name = "dataFinal", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        var resultado = api.clubeMaisRecorrente(inicio, fim, carregarPeriodo(inicio, fim));
        return Map.of("clube", exigirResultado(resultado));
    }

    @GetMapping("/contagem-de-clubes")
    public Map<String, Long> contagemDeClubesNoPeriodo(
            @RequestParam(name = "dataInicial", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(name = "dataFinal", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        var resultado = api.contagemDeClubesNoPeriodo(inicio, fim, carregarPeriodo(inicio, fim));
        return resultado;
    }

    @GetMapping("/contagem-por-funcao")
    public Map<String, Long> contagemPorFuncao(
            @RequestParam(name = "dataInicial", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(name = "dataFinal", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        var resultado = api.contagemPorFuncao(inicio, fim, carregarPeriodo(inicio, fim));
        return resultado;
    }

    private List<Time> carregarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new ParametroInvalidoException("A data inicial deve ser anterior ou igual à data final.");
        }
        return historico.carregarTodos();
    }

    private static <T> T exigirResultado(T resultado) {
        if (resultado == null) throw new RecursoNaoEncontradoException("Nenhum resultado encontrado.");
        return resultado;
    }
}
