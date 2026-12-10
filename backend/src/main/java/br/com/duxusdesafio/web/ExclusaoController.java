package br.com.duxusdesafio.web;

import br.com.duxusdesafio.web.exception.RecursoNaoEncontradoException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;

/** Exclusões explícitas, sem alterar o esquema ou as migrations. */
@RestController
@RequestMapping("/api/v1")
public class ExclusaoController {
    private final JdbcTemplate jdbc;

    public ExclusaoController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @DeleteMapping("/integrantes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void integrante(@PathVariable long id) {
        try {
            exigirRegistro(jdbc.update("DELETE FROM integrante WHERE id = ?", id));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Exclua primeiro as escalações que utilizam este integrante.");
        }
    }

    @DeleteMapping("/times/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void time(@PathVariable long id) {
        exigirRegistro(jdbc.update("DELETE FROM time_escalado WHERE id = ?", id));
    }

    @DeleteMapping("/clubes")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void clube(@RequestParam String nome) {
        exigirRegistro(jdbc.update("DELETE FROM time_escalado WHERE nome_do_clube = ?", nome));
    }

    @DeleteMapping("/dados")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void limpar() {
        jdbc.update("DELETE FROM composicao_time");
        jdbc.update("DELETE FROM time_escalado");
        jdbc.update("DELETE FROM integrante");
    }

    private static void exigirRegistro(int quantidade) {
        if (quantidade == 0) throw new RecursoNaoEncontradoException("Registro não encontrado.");
    }
}
