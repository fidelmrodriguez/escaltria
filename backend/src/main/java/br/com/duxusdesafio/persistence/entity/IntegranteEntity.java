package br.com.duxusdesafio.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "integrante")
public class IntegranteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 80)
    private String funcao;

    protected IntegranteEntity() {
        // Construtor utilizado pelo JPA.
    }

    public IntegranteEntity(String nome, String funcao) {
        this.nome = TextoObrigatorio.normalizar(nome, "o nome", 120);
        this.funcao = TextoObrigatorio.normalizar(funcao, "a função", 80);
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getFuncao() {
        return funcao;
    }
}
