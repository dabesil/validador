package io.github.dabesil.validador.cartao;

import io.github.dabesil.validador.ValidacaoException;
import io.github.dabesil.validador.CodigoErro;
import io.github.dabesil.validador.ValidadorUtils;

public final class CartaoCreditoValidator {
    /* F06: aceitar 12 a 19 dígitos após remover separadores permitidos. No Luhn,
       da direita para a esquerda, dobrar cada segundo dígito; subtrair 9 se o
       dobro exceder 9. O número é válido quando a soma resultante mod 10 = 0. */

    public static void cartao(String cartao) {
        ValidadorUtils.validarString(cartao);
        if (!cartao.matches("[0-9]+([ -][0-9]+)*")) {
            throw new ValidacaoException("Formato de cartão inválido");
        }
        cartao = cartao.replace(" ", "").replace("-", "");
        ValidadorUtils.validarTamanhoEntre(cartao, 12, 19);

        int soma = 0;
        int tamanho = cartao.length();

        for (int i = 1; i <= tamanho; i++) {
            int numero = cartao.charAt(tamanho - i) - '0';
            if (i % 2 == 0) {
                numero = numero * 2;
                soma += numero > 9 ? numero - 9 : numero;
            } else {
                soma += numero;
            }
        }

        if (soma % 10 != 0) {
            throw new ValidacaoException(CodigoErro.DIGITO_VERIFICADOR_INVALIDO, "Dígito verificador de cartão inválido");
        }

    }

}
