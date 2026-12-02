package io.github.dabesil.validador.documento;

import io.github.dabesil.validador.ValidacaoException;
import io.github.dabesil.validador.CodigoErro;
import io.github.dabesil.validador.ValidadorUtils;

import java.util.Locale;

public final class CnpjValidator {
    /* F02: validar 12 posições alfanuméricas e dois DVs numéricos, com ou
       sem máscara XX.XXX.XXX/XXXX-XX. Converter cada caractere da base para
       ASCII − 48. Para o primeiro DV usar pesos 5,4,3,2,9,8,7,6,5,4,3,2;
       para o segundo, acrescentar o primeiro DV e usar 6,5,4,3,2,9,8,7,6,5,4,3,2.
       Em cada etapa r = soma(valor × peso) mod 11; DV = 0 se r < 2, senão 11 − r. */

    private static final String REGEX_CNPJ = "[A-Z0-9]{12}[0-9]{2}";


    public static void cnpj(String valor) {
        ValidadorUtils.validarString(valor);
        if (!valor.matches("[A-Za-z0-9]{12}[0-9]{2}")
                && !valor.matches("[A-Za-z0-9]{2}\\.[A-Za-z0-9]{3}\\.[A-Za-z0-9]{3}/[A-Za-z0-9]{4}-[0-9]{2}")) {
            throw new ValidacaoException("Formato de CNPJ inválido");
        }
        valor = ValidadorUtils.removerMascara(valor).toUpperCase(Locale.ROOT);
        ValidadorUtils.validarNaoRepetido(valor);

        int primeiro = calcularDigito(valor, 12);
        int segundo = calcularDigito(valor, 13);

        if (primeiro != valor.charAt(12) - '0' || segundo != valor.charAt(13) - '0') {
            throw new ValidacaoException(CodigoErro.DIGITO_VERIFICADOR_INVALIDO, "Dígito verificador do CNPJ inválido");
        }

    }


    private static int calcularDigito(String cnpj, int quantidade) {
        int soma = 0;

        int pesoBase = 1;

        for (int i = 1; i <= quantidade; i++) {
            int digito = cnpj.charAt(quantidade - i) - '0';
            int peso = i + pesoBase;
            if (peso == 9)
                pesoBase = -7;

            soma += digito * (peso);
        }

        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

}
