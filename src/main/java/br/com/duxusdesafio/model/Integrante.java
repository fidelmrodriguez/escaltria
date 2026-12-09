package br.com.duxusdesafio.model;

public class Integrante {
    private final long id;
    private final String nome;
    private final String funcao;

    public Integrante(long id, String nome, String funcao) {
        if (nome == null || nome.isBlank() || funcao == null || funcao.isBlank()) {
            throw new IllegalArgumentException("Informe nome e função do integrante.");
        }
        this.id = id;
        this.nome = nome.strip();
        this.funcao = funcao.strip();
    }

    public long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getFuncao() {
        return funcao;
    }
}
