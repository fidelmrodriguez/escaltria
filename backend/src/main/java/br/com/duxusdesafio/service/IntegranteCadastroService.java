package br.com.duxusdesafio.service;

import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.persistence.MapeadorDominio;
import br.com.duxusdesafio.persistence.entity.IntegranteEntity;
import br.com.duxusdesafio.persistence.repository.IntegranteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class IntegranteCadastroService {
    private final IntegranteRepository integranteRepository;

    public IntegranteCadastroService(IntegranteRepository integranteRepository) {
        this.integranteRepository = integranteRepository;
    }

    /** Cadastra um integrante; nomes iguais são permitidos, pois a identidade é o ID. */
    @Transactional
    public Integrante cadastrar(String nome, String funcao) {
        var entidade = new IntegranteEntity(nome, funcao);
        return MapeadorDominio.paraIntegrante(integranteRepository.save(entidade));
    }

    /** Busca pela identidade persistida, sem expor entidades JPA ao consumidor. */
    @Transactional(readOnly = true)
    public Optional<Integrante> buscar(long id) {
        return integranteRepository.findById(id)
                .map(MapeadorDominio::paraIntegrante);
    }

    @Transactional(readOnly = true)
    public List<Integrante> listar() {
        return integranteRepository.findAllByOrderByNomeAscIdAsc().stream()
                .map(MapeadorDominio::paraIntegrante)
                .toList();
    }
}
