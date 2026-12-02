package io.github.dabesil.validador.documento;

import io.github.dabesil.validador.ValidacaoException;
import io.github.dabesil.validador.CodigoErro;
import io.github.dabesil.validador.ValidadorUtils;

public final class CpfValidator {
    /* F01: validar 11 dígitos, sem máscara ou em XXX.XXX.XXX-XX, rejeitando
       sequências iguais. Para os nove primeiros dígitos, calcular S = soma de
       dígito × peso (10 a 2); r = S mod 11 e DV = 0 se r < 2, senão 11 − r.
       Repetir com os dez primeiros dígitos e pesos 11 a 2; comparar ambos DVs. */

    public static void cpf(String valor) {
        ValidadorUtils.validarString(valor);
        if (!valor.matches("[0-9]{11}") && !valor.matches("[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2}")) {
            throw new ValidacaoException("Formato de CPF inválido");
        }
        valor = ValidadorUtils.removerMascara(valor);
        ValidadorUtils.validarApenasDigitos(valor);
        ValidadorUtils.validarTamanho(valor, 11);
        ValidadorUtils.validarNaoRepetido(valor);

        int primeiro = calcularDigito(valor, 9);
        int segundo = calcularDigito(valor, 10);

        if (primeiro != valor.charAt(9) - '0' || segundo != valor.charAt(10) - '0') {
            throw new ValidacaoException(CodigoErro.DIGITO_VERIFICADOR_INVALIDO, "Dígito verificador de CPF inválido");
        }

    }

    private static int calcularDigito(String cpf, int quantidade) {
        int soma = 0;

        for (int i = 0; i < quantidade; i++) {
            int digito = cpf.charAt(i) - '0';
            soma += digito * (quantidade + 1 - i);
        }

        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }


}
