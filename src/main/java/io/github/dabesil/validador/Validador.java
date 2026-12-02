package io.github.dabesil.validador;

import io.github.dabesil.validador.cartao.CartaoCreditoValidator;
import io.github.dabesil.validador.documento.CnpjValidator;
import io.github.dabesil.validador.documento.CpfValidator;
import io.github.dabesil.validador.email.EmailValidator;
import io.github.dabesil.validador.pix.ChavePixValidator;
import io.github.dabesil.validador.pix.PixCopiaEColaValidator;
import io.github.dabesil.validador.pix.TipoChavePix;
import io.github.dabesil.validador.placa.PlacaAntigaValidator;
import io.github.dabesil.validador.placa.PlacaMercosulValidator;
import io.github.dabesil.validador.placa.PlacaValidator;

/** Fachada local, sem estado e sem dependências de execução. */
public final class Validador {
    private Validador() {}

    private static ResultadoValidacao executar(Runnable tarefa) {
        try {
            tarefa.run();
            return new ResultadoValidacao(true, CodigoErro.OK, "Válido", null, null);
        } catch (ValidacaoException e) {
            return new ResultadoValidacao(false, e.codigo(), e.getMessage(), null, null);
        }
    }

    public static ResultadoValidacao cpf(String valor) { return executar(() -> CpfValidator.cpf(valor)); }
    public static ResultadoValidacao cnpj(String valor) { return executar(() -> CnpjValidator.cnpj(valor)); }
    public static ResultadoValidacao placaAntiga(String valor) { return executar(() -> PlacaAntigaValidator.placa(valor)); }
    public static ResultadoValidacao placaMercosul(String valor) { return executar(() -> PlacaMercosulValidator.placa(valor)); }
    public static ResultadoValidacao email(String valor) { return executar(() -> EmailValidator.validar(valor)); }
    public static ResultadoValidacao cartaoCredito(String valor) { return executar(() -> CartaoCreditoValidator.cartao(valor)); }
    public static ResultadoValidacao pixCopiaECola(String valor) { return executar(() -> PixCopiaEColaValidator.validar(valor)); }
    public static ResultadoValidacao chavePix(String valor) { return ChavePixValidator.validar(valor); }
    public static ResultadoValidacao chavePix(String valor, TipoChavePix tipo) { return ChavePixValidator.validar(valor, tipo); }

    public static ResultadoValidacao placa(String valor) {
        try {
            return new ResultadoValidacao(true, CodigoErro.OK, "Válido", PlacaValidator.placa(valor).name(), null);
        } catch (ValidacaoException e) {
            return new ResultadoValidacao(false, e.codigo(), e.getMessage(), null, null);
        }
    }
}
