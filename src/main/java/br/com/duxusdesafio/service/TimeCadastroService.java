package br.com.duxusdesafio.service;

import br.com.duxusdesafio.persistence.MapeadorDominio;
import br.com.duxusdesafio.persistence.entity.IntegranteEntity;
import br.com.duxusdesafio.persistence.entity.TimeEntity;
import br.com.duxusdesafio.persistence.repository.IntegranteRepository;
import br.com.duxusdesafio.persistence.repository.TimeRepository;
import br.com.duxusdesafio.service.exception.EscalacaoConflitoException;
import br.com.duxusdesafio.service.exception.IntegrantesNaoEncontradosException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TimeCadastroService {
    private static final String RESTRICAO_DATA = "uk_time_escalado_data";

    private final TimeRepository timeRepository;
    private final IntegranteRepository integranteRepository;

    public TimeCadastroService(TimeRepository timeRepository, IntegranteRepository integranteRepository) {
        this.timeRepository = timeRepository;
        this.integranteRepository = integranteRepository;
    }

    /**
     * Cria a escalação e todos os seus vínculos em uma única transação.
     * A seleção é feita por IDs existentes e mantém a ordem informada.
     */
    @Transactional
    public EscalacaoRegistrada cadastrar(String clube, LocalDate data, List<Long> idsIntegrantes) {
        if (data == null) {
            throw new IllegalArgumentException("Informe a data da escalação.");
        }
        validarIds(idsIntegrantes);
        List<Long> ids = List.copyOf(idsIntegrantes);

        // Busca em lote, sem uma consulta para cada ID.
        Map<Long, IntegranteEntity> encontrados = integranteRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(IntegranteEntity::getId, Function.identity()));

        List<Long> ausentes = ids.stream().filter(id -> !encontrados.containsKey(id)).toList();
        if (!ausentes.isEmpty()) {
            throw new IntegrantesNaoEncontradosException(ausentes);
        }

        // O banco não garante que findAllById devolva os registros na ordem solicitada.
        List<IntegranteEntity> integrantes = ids.stream().map(encontrados::get).toList();
        var time = new TimeEntity(clube, data, integrantes);
        if (timeRepository.existsByData(data)) {
            throw new EscalacaoConflitoException(data);
        }

        try {
            // O flush traz uma eventual violação de unicidade concorrente para esta fronteira.
            // A restrição no banco continua sendo a garantia definitiva, além da consulta prévia.
            return converter(timeRepository.saveAndFlush(time));
        } catch (DataIntegrityViolationException excecao) {
            if (violaUnicidadeDaData(excecao)) {
                throw new EscalacaoConflitoException(data, excecao);
            }
            throw excecao;
        }
    }

    @Transactional(readOnly = true)
    public List<EscalacaoRegistrada> listar() {
        return timeRepository.findAllByOrderByDataAsc().stream()
                .map(TimeCadastroService::converter)
                .toList();
    }

    @Transactional(readOnly = true)
    public java.util.Optional<EscalacaoRegistrada> buscar(long id) {
        return timeRepository.findById(id).map(TimeCadastroService::converter);
    }

    private static void validarIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("Selecione pelo menos um integrante.");
        }
        Set<Long> unicos = new HashSet<>();
        for (Long id : ids) {
            if (id == null || id <= 0) {
                throw new IllegalArgumentException("Informe IDs válidos de integrantes.");
            }
            if (!unicos.add(id)) {
                throw new IllegalArgumentException("Integrante repetido na escalação.");
            }
        }
    }

    /** Só traduz a violação da restrição de data; demais falhas não são mascaradas. */
    private static boolean violaUnicidadeDaData(Throwable falha) {
        for (Throwable causa = falha; causa != null; causa = causa.getCause()) {
            if (causa instanceof ConstraintViolationException violacao) {
                String nome = violacao.getConstraintName();
                if (nome != null && RESTRICAO_DATA.equalsIgnoreCase(nome)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static EscalacaoRegistrada converter(TimeEntity time) {
        return new EscalacaoRegistrada(time.getId(), time.getNomeDoClube(), time.getData(),
                MapeadorDominio.paraIntegrantes(time));
    }
}
