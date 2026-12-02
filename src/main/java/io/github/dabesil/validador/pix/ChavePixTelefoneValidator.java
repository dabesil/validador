package io.github.dabesil.validador.pix;

import io.github.dabesil.validador.ValidacaoException;
import io.github.dabesil.validador.CodigoErro;
import io.github.dabesil.validador.ValidadorUtils;

public final class ChavePixTelefoneValidator {
    /* F09: verificar telefone internacional E.164 com +, código do país e
       até 15 dígitos; informar a necessidade de formato internacional quando
       faltar o prefixo ou o código. A forma não prova que o número existe. */

    private ChavePixTelefoneValidator() {}

    public static void validar(String telefone) {
        ValidadorUtils.validarString(telefone);

        if (telefone.startsWith("+55")) {
            if (!telefone.matches("\\+55[1-9][0-9]9[0-9]{8}")) {
                throw new ValidacaoException(CodigoErro.TELEFONE_PIX_INTERNACIONAL_OBRIGATORIO, "Informe o telefone no formato internacional completo");
            }
        } else if (!telefone.matches("\\+[1-9][0-9]{1,14}")) {
            throw new ValidacaoException(CodigoErro.TELEFONE_PIX_INTERNACIONAL_OBRIGATORIO, "Informe o telefone no formato internacional completo");
        }
    }
}
