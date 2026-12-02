package io.github.dabesil.validador;

public class ValidadorUtils {

    /** Exige um valor não nulo e que contenha algum caractere além de espaços. */
    public static void validarString(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException(CodigoErro.CAMPO_OBRIGATORIO, "Valor deve ser informado");
        }
    }

    /**
     * Remove pontos, hífens, barras, parênteses e espaços usados em máscaras
     * de CPF, CNPJ e telefone. Preserva letras, dígitos e o prefixo + do telefone.
     * Não valida posições nem formatos: valide a entrada antes da remoção.
     *
     * @param valor valor não nulo e não vazio
     * @return valor sem os separadores e espaços
     * @throws ValidacaoException se o valor for nulo, vazio ou só tiver espaços
     */
    public static String removerMascara(String valor) {
        validarString(valor);
        StringBuilder resultado = new StringBuilder(valor.length());
        for (int i = 0; i < valor.length(); i++) {
            char caractere = valor.charAt(i);
            if (".-/()".indexOf(caractere) < 0 && !Character.isWhitespace(caractere)
                    && !Character.isSpaceChar(caractere)) {
                resultado.append(caractere);
            }
        }
        return resultado.toString();
    }

    /** Exige somente os dígitos ASCII de 0 a 9, sem remover máscaras. */
    public static void validarApenasDigitos(String valor) {
        validarString(valor);
        for (int i = 0; i < valor   .length(); i++) {
            char caractere = valor.charAt(i);
            if (caractere < '0' || caractere > '9') {
                throw new ValidacaoException("Valor deve conter apenas dígitos");
            }
        }
    }

    /** Exige apenas letras ASCII e dígitos ASCII, sem remover máscaras. */
    public static void validarAlfanumericoAscii(String valor) {
        validarString(valor);
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'A' && c <= 'Z')
                    || (c >= 'a' && c <= 'z'))) {
                throw new ValidacaoException("Valor deve conter apenas letras e dígitos ASCII");
            }
        }
    }

    /** Exige o tamanho exato em unidades UTF-16, conforme String.length(). */
    public static void validarTamanho(String valor, int tamanho) {
        if (tamanho < 0) {
            throw new IllegalArgumentException("Tamanho não pode ser negativo");
        }
        validarString(valor);
        if (valor.length() != tamanho) {
            throw new ValidacaoException(CodigoErro.COMPRIMENTO_INVALIDO, "Tamanho inválido");
        }
    }

    /** Exige tamanho entre os limites inclusivos, em unidades UTF-16. */
    public static void validarTamanhoEntre(String valor, int minimo, int maximo) {
        if (minimo < 0 || maximo < minimo) {
            throw new IllegalArgumentException("Intervalo de tamanho inválido");
        }
        validarString(valor);
        if (valor.length() < minimo || valor.length() > maximo) {
            throw new ValidacaoException(CodigoErro.COMPRIMENTO_INVALIDO, "Tamanho fora do intervalo permitido");
        }
    }

    /** Rejeita sequências compostas por um único caractere repetido. */
    public static void validarNaoRepetido(String valor) {
        validarString(valor);
        for (int i = 1; i < valor.length(); i++) {
            if (valor.charAt(i) != valor.charAt(0)) {
                return;
            }
        }
        throw new ValidacaoException(CodigoErro.SEQUENCIA_REPETIDA, "Sequência repetida não é permitida");
    }
}
