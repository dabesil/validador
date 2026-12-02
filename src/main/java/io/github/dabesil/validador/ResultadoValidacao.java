package io.github.dabesil.validador;

/** Resultado imutável; tipo é preenchido pelos detectores e chave apenas para Pix. */
public record ResultadoValidacao(boolean valido, CodigoErro codigo, String mensagem, String tipo, String chave) {
    public ResultadoValidacao {
        java.util.Objects.requireNonNull(codigo);
        java.util.Objects.requireNonNull(mensagem);
        if (valido != (codigo == CodigoErro.OK)) throw new IllegalArgumentException("Resultado inconsistente");
    }
}
