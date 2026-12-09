package br.com.duxusdesafio.persistence;

import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.model.Time;
import br.com.duxusdesafio.persistence.entity.ComposicaoTimeEntity;
import br.com.duxusdesafio.persistence.entity.IntegranteEntity;
import br.com.duxusdesafio.persistence.entity.TimeEntity;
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
                .map(HistoricoEscalacoes::converterTime)
                .toList();
    }

    private static Time converterTime(TimeEntity time) {
        List<Integrante> integrantes = time.getComposicao().stream()
                .map(ComposicaoTimeEntity::getIntegrante)
                .map(HistoricoEscalacoes::converterIntegrante)
                .toList();
        return new Time(time.getNomeDoClube(), time.getData(), integrantes);
    }

    private static Integrante converterIntegrante(IntegranteEntity integrante) {
        return new Integrante(integrante.getId(), integrante.getNome(), integrante.getFuncao());
    }
}
