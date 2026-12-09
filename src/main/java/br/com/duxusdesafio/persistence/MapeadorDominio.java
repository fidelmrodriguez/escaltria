package br.com.duxusdesafio.persistence;

import br.com.duxusdesafio.model.Integrante;
import br.com.duxusdesafio.model.Time;
import br.com.duxusdesafio.persistence.entity.ComposicaoTimeEntity;
import br.com.duxusdesafio.persistence.entity.IntegranteEntity;
import br.com.duxusdesafio.persistence.entity.TimeEntity;

import java.util.List;

/** Converte entidades persistidas em objetos independentes do contexto JPA. */
public final class MapeadorDominio {
    private MapeadorDominio() {
    }

    public static Integrante paraIntegrante(IntegranteEntity integrante) {
        return new Integrante(integrante.getId(), integrante.getNome(), integrante.getFuncao());
    }

    public static List<Integrante> paraIntegrantes(TimeEntity time) {
        return time.getComposicao().stream()
                .map(ComposicaoTimeEntity::getIntegrante)
                .map(MapeadorDominio::paraIntegrante)
                .toList();
    }

    public static Time paraTime(TimeEntity time) {
        return new Time(time.getNomeDoClube(), time.getData(), paraIntegrantes(time));
    }
}
