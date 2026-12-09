package br.com.duxusdesafio.persistence.repository;

import br.com.duxusdesafio.persistence.entity.TimeEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TimeRepository extends JpaRepository<TimeEntity, Long> {

    /**
     * Carrega o histórico completo com a composição e seus integrantes.
     * O grafo evita consultas adicionais por time ou por integrante durante a análise.
     * A filtragem de datas e as agregações continuam sob responsabilidade do ApiService.
     */
    @EntityGraph(attributePaths = {"composicao", "composicao.integrante"})
    List<TimeEntity> findAllByOrderByDataAsc();

    @EntityGraph(attributePaths = {"composicao", "composicao.integrante"})
    java.util.Optional<TimeEntity> findById(Long id);

    /** Consulta de existência destinada à validação do cadastro de uma escalação. */
    boolean existsByData(LocalDate data);
}
