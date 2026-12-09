package br.com.duxusdesafio.web;

import br.com.duxusdesafio.web.exception.ParametroInvalidoException;
import br.com.duxusdesafio.web.exception.RecursoNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;
import java.util.TreeMap;

/** Traduz falhas esperadas da API para o formato Problem Details (RFC 9457). */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail camposInvalidos(MethodArgumentNotValidException excecao) {
        Map<String, String> campos = new TreeMap<>();
        excecao.getBindingResult().getFieldErrors().forEach(erro ->
                campos.putIfAbsent(erro.getField(), erro.getDefaultMessage()));

        var problema = problema(HttpStatus.BAD_REQUEST, "VALIDACAO",
                "Dados inválidos", "Revise os campos informados.");
        problema.setProperty("campos", campos);
        return problema;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail corpoInvalido() {
        // Não expõe o conteúdo recebido nem mensagens internas do desserializador.
        return problema(HttpStatus.BAD_REQUEST, "CORPO_INVALIDO",
                "Corpo inválido", "Informe um corpo JSON válido.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail tipoInvalido(MethodArgumentTypeMismatchException excecao) {
        return problema(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO",
                "Parâmetro inválido", "Formato inválido para o parâmetro " + excecao.getName() + ".");
    }

    @ExceptionHandler(org.springframework.web.bind.MissingServletRequestParameterException.class)
    public ProblemDetail parametroAusente(org.springframework.web.bind.MissingServletRequestParameterException excecao) {
        return problema(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO", "Parâmetro inválido",
                "Informe o parâmetro " + excecao.getParameterName() + ".");
    }

    @ExceptionHandler(ParametroInvalidoException.class)
    public ProblemDetail parametroInvalido(ParametroInvalidoException excecao) {
        return problema(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO",
                "Parâmetro inválido", excecao.getMessage());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail recursoNaoEncontrado(RecursoNaoEncontradoException excecao) {
        return problema(HttpStatus.NOT_FOUND, "RECURSO_NAO_ENCONTRADO",
                "Recurso não encontrado", excecao.getMessage());
    }

    @ExceptionHandler(br.com.duxusdesafio.service.exception.EscalacaoConflitoException.class)
    public ProblemDetail conflito(br.com.duxusdesafio.service.exception.EscalacaoConflitoException excecao) {
        return problema(HttpStatus.CONFLICT, "ESCALACAO_CONFLITO", "Data ocupada", excecao.getMessage());
    }

    @ExceptionHandler(br.com.duxusdesafio.service.exception.IntegrantesNaoEncontradosException.class)
    public ProblemDetail integrantesAusentes(br.com.duxusdesafio.service.exception.IntegrantesNaoEncontradosException excecao) {
        var resposta = problema(HttpStatus.UNPROCESSABLE_CONTENT, "INTEGRANTES_NAO_ENCONTRADOS",
                "Integrantes não encontrados", excecao.getMessage());
        resposta.setProperty("ids", excecao.getIds());
        return resposta;
    }

    private static ProblemDetail problema(HttpStatus status, String codigo, String titulo, String detalhe) {
        var problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(titulo);
        problema.setProperty("codigo", codigo);
        return problema;
    }
}
