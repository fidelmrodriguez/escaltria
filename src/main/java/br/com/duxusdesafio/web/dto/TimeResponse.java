package br.com.duxusdesafio.web.dto;

import br.com.duxusdesafio.service.EscalacaoRegistrada;
import java.time.LocalDate;
import java.util.List;

public record TimeResponse(long id, String clube, LocalDate data, List<IntegranteResponse> integrantes) {
    public static TimeResponse de(EscalacaoRegistrada time) {
        return new TimeResponse(time.id(), time.clube(), time.data(),
                time.integrantes().stream().map(IntegranteResponse::de).toList());
    }
}
