package br.com.duxusdesafio.persistence;

import br.com.duxusdesafio.model.Time;
import br.com.duxusdesafio.persistence.repository.TimeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Fronteira de leitura entre a persistência e o núcleo de análise em Java. */
@Service
public class HistoricoEscalacoes {
    private final TimeRepository timeRepository;

    public HistoricoEscalacoes(TimeRepository timeRepository) {
        this.timeRepository = timeRepository;
    }

    /**
     * Recupera todos os times e converte os vínculos dentro da transação.
     * O resultado é uma lista não modificável de objetos de domínio, sem proxies JPA,
     * que pode ser processada pelo ApiService mesmo após fechar o contexto.
     */
    @Transactional(readOnly = true)
    public List<Time> carregarTodos() {
        return timeRepository.findAllByOrderByDataAsc().stream()
                .map(MapeadorDominio::paraTime)
                .toList();
    }
}
