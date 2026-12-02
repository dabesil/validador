package io.github.dabesil.validador.pix;

import io.github.dabesil.validador.CodigoErro;
import io.github.dabesil.validador.ResultadoValidacao;
import io.github.dabesil.validador.ValidacaoException;
import io.github.dabesil.validador.ValidadorUtils;
import java.util.Objects;

public final class ChavePixValidator {
    /* F12: identificar a forma da chave e delegar ao validador correspondente,
       preservando o tipo reconhecido e seu erro específico; 11 dígitos são CPF. */
    private ChavePixValidator() {}

    /** Identifica a chave pela forma antes de validar, preservando erros do tipo. */
    public static ResultadoValidacao validar(String valor) {
        try {
            ValidadorUtils.validarString(valor);
        } catch (ValidacaoException e) {
            return new ResultadoValidacao(false, e.codigo(), e.getMessage(), null, valor);
        }
        TipoChavePix tipo = detectar(valor);
        if (tipo == null) {
            return new ResultadoValidacao(false, CodigoErro.TIPO_PIX_NAO_IDENTIFICADO,
                    "Tipo de chave Pix não identificado", null, valor);
        }
        return validar(valor, tipo);
    }

    public static ResultadoValidacao validar(String valor, TipoChavePix tipo) {
        Objects.requireNonNull(tipo, "Tipo de chave Pix deve ser informado");
        try {
            switch (tipo) {
                case CPF -> ChavePixCpfValidator.validar(valor);
                case CNPJ -> ChavePixCnpjValidator.validar(valor);
                case TELEFONE -> ChavePixTelefoneValidator.validar(valor);
                case EMAIL -> ChavePixEmailValidator.validar(valor);
                case ALEATORIA -> ChavePixAleatoriaValidator.validar(valor);
            }
            return new ResultadoValidacao(true, CodigoErro.OK, "Válido", tipo.name(), valor);
        } catch (ValidacaoException e) {
            return new ResultadoValidacao(false, e.codigo(), e.getMessage(), tipo.name(), valor);
        }
    }

    private static TipoChavePix detectar(String valor) {
        if (valor.contains("@")) return TipoChavePix.EMAIL;
        if (valor.startsWith("+")) return TipoChavePix.TELEFONE;
        if (valor.matches("[0-9]{11}") || valor.matches("[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2}")) return TipoChavePix.CPF;
        if (valor.matches("[A-Za-z0-9]{12}[0-9]{2}") || valor.matches("[A-Za-z0-9]{2}\\.[A-Za-z0-9]{3}\\.[A-Za-z0-9]{3}/[A-Za-z0-9]{4}-[0-9]{2}")) return TipoChavePix.CNPJ;
        if (valor.length() == 36 && valor.charAt(8) == '-' && valor.charAt(13) == '-'
                && valor.charAt(18) == '-' && valor.charAt(23) == '-') return TipoChavePix.ALEATORIA;
        return null;
    }
}
