package io.github.dabesil.validador.placa;

import io.github.dabesil.validador.ValidacaoException;
import io.github.dabesil.validador.ValidadorUtils;

public final class PlacaMercosulValidator {
    /* F04: reconhecer três letras, um dígito, uma letra e dois dígitos ASCII,
       sem separador; aceitar letras minúsculas. */

    public static void placa(String placa) {
        ValidadorUtils.validarString(placa);
        if (!placa.matches("[A-Za-z]{3}[0-9][A-Za-z][0-9]{2}")) {
            throw new ValidacaoException("Formato de placa Mercosul inválido");
        }
    }
}
