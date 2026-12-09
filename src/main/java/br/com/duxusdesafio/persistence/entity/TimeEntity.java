package br.com.duxusdesafio.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "time_escalado", uniqueConstraints = @UniqueConstraint(
        name = "uk_time_escalado_data", columnNames = "data"))
public class TimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_do_clube", nullable = false, length = 120)
    private String nomeDoClube;

    @Column(nullable = false)
    private LocalDate data;

    @OneToMany(mappedBy = "time", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ComposicaoTimeEntity> composicao = new ArrayList<>();

    protected TimeEntity() {
        // Construtor utilizado pelo JPA.
    }

    /**
     * Cria uma escalação completa com integrantes previamente cadastrados.
     * A identidade dos participantes é definida pelo ID, não pelo nome.
     */
    public TimeEntity(String nomeDoClube, LocalDate data, List<IntegranteEntity> integrantes) {
        this.nomeDoClube = TextoObrigatorio.normalizar(nomeDoClube, "o clube", 120);
        if (data == null) {
            throw new IllegalArgumentException("Informe a data da escalação.");
        }
        this.data = data;
        if (integrantes == null || integrantes.isEmpty()) {
            throw new IllegalArgumentException("Selecione pelo menos um integrante.");
        }

        Set<Long> ids = new HashSet<>();
        for (IntegranteEntity integrante : integrantes) {
            if (integrante == null || integrante.getId() == null || integrante.getId() <= 0) {
                throw new IllegalArgumentException("Selecione integrantes previamente cadastrados.");
            }
            if (!ids.add(integrante.getId())) {
                throw new IllegalArgumentException("Integrante repetido na escalação.");
            }
            // O vínculo nasce associado ao time; o cascade persiste somente a composição.
            composicao.add(new ComposicaoTimeEntity(this, integrante));
        }
    }

    public Long getId() {
        return id;
    }

    public String getNomeDoClube() {
        return nomeDoClube;
    }

    public LocalDate getData() {
        return data;
    }

    public List<ComposicaoTimeEntity> getComposicao() {
        return List.copyOf(composicao);
    }
}
