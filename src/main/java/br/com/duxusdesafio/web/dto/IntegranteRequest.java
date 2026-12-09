package br.com.duxusdesafio.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Dados necessários para cadastrar um integrante. O ID é gerado pelo banco. */
public record IntegranteRequest(
        @NotBlank(message = "Informe o nome.")
        @Size(max = 120, message = "O nome deve ter até 120 caracteres.")
        String nome,
        @NotBlank(message = "Informe a função.")
        @Size(max = 80, message = "A função deve ter até 80 caracteres.")
        String funcao) {

    // A validação considera os textos normalizados, como na camada de persistência.
    public IntegranteRequest {
        nome = nome == null ? null : nome.strip();
        funcao = funcao == null ? null : funcao.strip();
    }
}
