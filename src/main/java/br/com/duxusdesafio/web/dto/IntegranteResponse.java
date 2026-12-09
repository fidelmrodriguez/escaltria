package br.com.duxusdesafio.web.dto;

import br.com.duxusdesafio.model.Integrante;

/** Representação pública de um integrante, independente do modelo persistido. */
public record IntegranteResponse(long id, String nome, String funcao) {

    public static IntegranteResponse de(Integrante integrante) {
        return new IntegranteResponse(integrante.getId(), integrante.getNome(), integrante.getFuncao());
    }
}
