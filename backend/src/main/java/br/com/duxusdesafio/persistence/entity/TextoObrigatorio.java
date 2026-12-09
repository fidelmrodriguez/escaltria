package br.com.duxusdesafio.persistence.entity;

/** Validação dos textos de cadastro antes de acessar o banco. */
final class TextoObrigatorio {
    private TextoObrigatorio() {
    }

    static String normalizar(String texto, String campo, int limite) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Informe " + campo + ".");
        }
        String valor = texto.strip();
        if (valor.length() > limite) {
            throw new IllegalArgumentException(campo + " deve ter até " + limite + " caracteres.");
        }
        return valor;
    }
}
