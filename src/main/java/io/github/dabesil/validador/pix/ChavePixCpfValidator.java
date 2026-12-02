package io.github.dabesil.validador.pix;

import io.github.dabesil.validador.documento.CpfValidator;

public final class ChavePixCpfValidator {
    /* F07: validar a chave como CPF, aceitando máscara e delegando a F01;
       preservar o erro específico de dígito verificador. O cálculo está em
       CpfValidator. */
    private ChavePixCpfValidator() {}
    public static void validar(String valor) { CpfValidator.cpf(valor); }
}
