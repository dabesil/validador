package io.github.dabesil.validador.placa;

import io.github.dabesil.validador.ValidacaoException;
import io.github.dabesil.validador.ValidadorUtils;

public final class PlacaAntigaValidator {
    /* F03: reconhecer três letras ASCII e quatro dígitos, com hífen opcional
       exclusivamente entre os dois grupos; aceitar letras minúsculas. */

    private static final String REGEX_PLACA = "[A-Za-z]{3}-?[0-9]{4}";


    public static void placa(String placa) {
        ValidadorUtils.validarString(placa);

        if (!placa.matches(REGEX_PLACA)){
            throw new ValidacaoException("Formato de placa antiga inválido");
        }
    }

}
