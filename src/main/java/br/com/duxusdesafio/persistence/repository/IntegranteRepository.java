package br.com.duxusdesafio.persistence.repository;

import br.com.duxusdesafio.persistence.entity.IntegranteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IntegranteRepository extends JpaRepository<IntegranteEntity, Long> {

    /** Lista os integrantes para seleção, inclusive homônimos cadastrados com IDs distintos. */
    List<IntegranteEntity> findAllByOrderByNomeAscIdAsc();
}
