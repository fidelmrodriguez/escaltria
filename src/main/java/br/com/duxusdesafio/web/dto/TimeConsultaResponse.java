package br.com.duxusdesafio.web.dto;

import br.com.duxusdesafio.model.Time;
import java.time.LocalDate;
import java.util.List;

/** Resultado da consulta por data, sem expor entidades ou vínculos internos. */
public record TimeConsultaResponse(LocalDate data, String clube, List<IntegranteResponse> integrantes) {
    public static TimeConsultaResponse de(Time time) {
        return new TimeConsultaResponse(time.getData(), time.getNomeDoClube(), time.getComposicao().stream()
                .map(vinculo -> IntegranteResponse.de(vinculo.getIntegrante())).toList());
    }
}
