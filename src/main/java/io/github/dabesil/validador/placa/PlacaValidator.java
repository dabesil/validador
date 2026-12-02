package io.github.dabesil.validador.placa;

import io.github.dabesil.validador.ValidacaoException;
import io.github.dabesil.validador.CodigoErro;
import io.github.dabesil.validador.ValidadorUtils;

public final class PlacaValidator {
    /* F14: delegar às validações de placa antiga e Mercosul, classificando o
       formato reconhecido; em falha, informar os dois formatos aceitos. */

    public static TipoPlaca placa(String placa) {
        ValidadorUtils.validarString(placa);
        try {
            PlacaAntigaValidator.placa(placa);
            return TipoPlaca.ANTIGA;
        } catch (ValidacaoException ignorada) {
            // Se não for antiga, tentar o formato Mercosul.
        }
        try {
            PlacaMercosulValidator.placa(placa);
            return TipoPlaca.MERCOSUL;
        } catch (ValidacaoException ignorada) {
            throw new ValidacaoException(CodigoErro.PLACA_NAO_RECONHECIDA, "Informe uma placa ABC-1234 ou ABC1D23");
        }
    }
}
