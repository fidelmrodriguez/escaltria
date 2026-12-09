package br.com.duxusdesafio.web.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public record TimeRequest(
        @NotBlank(message = "Informe o clube.")
        @Size(max = 120, message = "O clube deve ter até 120 caracteres.") String clube,
        @NotNull(message = "Informe a data da escalação.") LocalDate data,
        @NotEmpty(message = "Selecione pelo menos um integrante.")
        List<@NotNull(message = "Informe um ID.") @Positive(message = "O ID deve ser positivo.") Long> idsIntegrantes) {
    public TimeRequest {
        clube = clube == null ? null : clube.strip();
    }
}
