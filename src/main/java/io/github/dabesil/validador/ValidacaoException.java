package io.github.dabesil.validador;

public class ValidacaoException extends RuntimeException {
    private final CodigoErro codigo;

    public ValidacaoException(String message) {
        this(CodigoErro.FORMATO_INVALIDO, message);
    }

    public ValidacaoException(CodigoErro codigo, String message) {
        super(message);
        this.codigo = java.util.Objects.requireNonNull(codigo);
    }

    public CodigoErro codigo() { return codigo; }
}
