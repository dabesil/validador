package io.github.dabesil.validador.pix;

import io.github.dabesil.validador.documento.CnpjValidator;

public final class ChavePixCnpjValidator {
    /* F08: aceitar CNPJ numérico e alfanumérico, normalizar a máscara permitida
       e delegar a validação e o cálculo de DVs a CnpjValidator. A validação
       é local e não comprova que a chave esteja registrada no DICT. */
    private ChavePixCnpjValidator() {}
    public static void validar(String valor) { CnpjValidator.cnpj(valor); }
}
