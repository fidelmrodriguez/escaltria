package br.com.duxusdesafio.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** Vínculo explícito entre uma escalação e um integrante, com identidade própria. */
@Entity
@Table(name = "composicao_time", uniqueConstraints = @UniqueConstraint(
        name = "uk_composicao_time_integrante", columnNames = {"id_time", "id_integrante"}))
public class ComposicaoTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_time", nullable = false,
            foreignKey = @ForeignKey(name = "fk_composicao_time_time"))
    private TimeEntity time;

    // Sem cascade: um integrante tem ciclo de vida próprio e pode participar de vários times.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_integrante", nullable = false,
            foreignKey = @ForeignKey(name = "fk_composicao_time_integrante"))
    private IntegranteEntity integrante;

    protected ComposicaoTimeEntity() {
        // Construtor utilizado pelo JPA.
    }

    ComposicaoTimeEntity(TimeEntity time, IntegranteEntity integrante) {
        this.time = time;
        this.integrante = integrante;
    }

    public Long getId() {
        return id;
    }

    public TimeEntity getTime() {
        return time;
    }

    public IntegranteEntity getIntegrante() {
        return integrante;
    }
}
