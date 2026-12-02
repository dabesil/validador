package io.github.dabesil.validador.pix;

import io.github.dabesil.validador.ValidacaoException;
import io.github.dabesil.validador.ValidadorUtils;

public final class ChavePixAleatoriaValidator {
    /* F11: reconhecer a representação canônica hexadecimal de UUID em grupos
       8-4-4-4-12, com hífens nas posições fixas. A estrutura não prova registro. */
    private ChavePixAleatoriaValidator() {}
    public static void validar(String valor) {
        ValidadorUtils.validarString(valor);
        if (!valor.matches("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}")) {
            throw new ValidacaoException("Formato de chave aleatória inválido");
        }
    }
}
