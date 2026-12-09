package br.com.duxusdesafio.service;

import br.com.duxusdesafio.model.ComposicaoTime;
import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.model.Time;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Objects;

/**
 * Service que possuirá as regras de negócio para o processamento dos dados
 * solicitados no desafio!
 */
@Service
public class ApiService {

    /**
     * Busca a escalação da data exata. Retorna null quando a data não possui escalação.
     */
    public Time timeDaData(LocalDate data, List<Time> todosOsTimes) {
        Objects.requireNonNull(data, "Informe a data da consulta.");
        return todosOsTimes.stream()
                .filter(time -> data.equals(time.getData()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Retorna o integrante presente no maior número de escalações do período.
     * A identidade é o ID, mesmo quando os registros são objetos Java distintos.
     * Em empate, retorna o integrante de menor ID; sem participações, retorna null.
     */
    public Integrante integranteMaisUsado(LocalDate dataInicial, LocalDate dataFinal, List<Time> todosOsTimes) {
        Map<Long, Long> participacoes = new HashMap<>();
        Integrante vencedor = null;
        long maiorContagem = 0;

        Iterator<Time> times = timesNoPeriodo(dataInicial, dataFinal, todosOsTimes).iterator();
        while (times.hasNext()) {
            for (ComposicaoTime vinculo : times.next().getComposicao()) {
                Integrante integrante = vinculo.getIntegrante();
                long id = integrante.getId();
                // A composição já garante que cada ID aparece no máximo uma vez por escalação.
                long quantidade = participacoes.merge(id, 1L, Long::sum);
                if (vencedor == null || quantidade > maiorContagem
                        || (quantidade == maiorContagem && id < vencedor.getId())) {
                    vencedor = integrante;
                    maiorContagem = quantidade;
                }
            }
        }

        return vencedor;
    }

    /**
     * Vai retornar uma lista com os nomes dos integrantes do time mais recorrente dentro do período.
     * OBS: Time é o clube + composição em determinada data
     */
    public List<String> integrantesDoTimeMaisRecorrente(LocalDate dataInicial, LocalDate dataFinal, List<Time> todosOsTimes){
        // TODO Implementar método seguindo as instruções!
        return null;
    }

    /** Retorna a função com mais participações; em empate, usa a ordem natural do nome. */
    public String funcaoMaisRecorrente(LocalDate dataInicial, LocalDate dataFinal, List<Time> todosOsTimes) {
        return nomeMaisFrequente(contagemPorFuncao(dataInicial, dataFinal, todosOsTimes));
    }

    /**
     * Retorna o clube com mais escalações ou null se o período estiver vazio.
     * Em empate, prevalece o menor nome na ordem natural de String.
     */
    public String clubeMaisRecorrente(LocalDate dataInicial, LocalDate dataFinal, List<Time> todosOsTimes) {
        return nomeMaisFrequente(contagemDeClubesNoPeriodo(dataInicial, dataFinal, todosOsTimes));
    }

    private String nomeMaisFrequente(Map<String, Long> contagens) {
        String vencedor = null;
        long maiorContagem = 0;
        for (Map.Entry<String, Long> entrada : contagens.entrySet()) {
            String nome = entrada.getKey();
            long quantidade = entrada.getValue();
            if (quantidade > maiorContagem || (quantidade == maiorContagem && nome.compareTo(vencedor) < 0)) {
                vencedor = nome;
                maiorContagem = quantidade;
            }
        }
        return vencedor;
    }


    /**
     * Vai retornar o número (quantidade) de aparições de cada Clube participante no período
     */
    public Map<String, Long> contagemDeClubesNoPeriodo(LocalDate dataInicial, LocalDate dataFinal, List<Time> todosOsTimes) {
        return timesNoPeriodo(dataInicial, dataFinal, todosOsTimes)
                .collect(Collectors.groupingBy(Time::getNomeDoClube, Collectors.counting()));
    }

    /** Limites inclusivos. Uma extremidade nula deixa aquele lado do intervalo aberto. */
    private Stream<Time> timesNoPeriodo(LocalDate inicio, LocalDate fim, List<Time> times) {
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new IllegalArgumentException("A data inicial deve ser anterior ou igual à data final.");
        }
        return times.stream()
                .filter(time -> inicio == null || !time.getData().isBefore(inicio))
                .filter(time -> fim == null || !time.getData().isAfter(fim));
    }

    /** Conta cada participação na escalação, inclusive as do mesmo integrante em datas diferentes. */
    public Map<String, Long> contagemPorFuncao(LocalDate dataInicial, LocalDate dataFinal, List<Time> todosOsTimes) {
        return timesNoPeriodo(dataInicial, dataFinal, todosOsTimes)
                .flatMap(time -> time.getComposicao().stream())
                .map(ComposicaoTime::getIntegrante)
                .collect(Collectors.groupingBy(Integrante::getFuncao, Collectors.counting()));
    }
}
