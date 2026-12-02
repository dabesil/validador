package io.github.dabesil.validador.cartao;

import io.github.dabesil.validador.ValidacaoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CartaoCreditoValidatorTest {
    @ParameterizedTest
    @ValueSource(strings = {"4111111111111111", "5555555555554444", "4111 1111 1111 1111",
            "5555-5555-5555-4444", "4111-1111 1111-1111", "123456789015", "1234567890123456785"})
    void aceitaLuhnValidoComTamanhosEMascarasPermitidos(String valor) {
        assertDoesNotThrow(() -> CartaoCreditoValidator.cartao(valor));
    }

    @Test
    void rejeitaCampoNulo() {
        assertEquals("Valor deve ser informado",
                assertThrows(ValidacaoException.class, () -> CartaoCreditoValidator.cartao(null)).getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t"})
    void rejeitaCampoVazio(String valor) {
        assertEquals("Valor deve ser informado",
                assertThrows(ValidacaoException.class, () -> CartaoCreditoValidator.cartao(valor)).getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {" 4111111111111111", "4111111111111111 ", "-4111111111111111",
            "4111111111111111-", "4111--1111-1111-1111", "4111  1111 1111 1111",
            "4111 -1111-1111-1111", "4111.1111.1111.1111", "4111/1111/1111/1111",
            "(4111)111111111111", "4111\t111111111111", "411111111111111a", "４１１１１１１１１１１１１１１１"})
    void rejeitaFormatoInvalido(String valor) {
        ValidacaoException erro = assertThrows(ValidacaoException.class, () -> CartaoCreditoValidator.cartao(valor));
        assertEquals("Formato de cartão inválido", erro.getMessage());
        assertFalse(erro.getMessage().contains(valor));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345678903", "12345678901234567894", "123 45678903", "12345-678901234567894"})
    void rejeitaTamanhoForaDosLimites(String valor) {
        assertEquals("Tamanho fora do intervalo permitido",
                assertThrows(ValidacaoException.class, () -> CartaoCreditoValidator.cartao(valor)).getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"4111111111111112", "5555-5555-5555-4445", "123456789016", "1234567890123456786"})
    void rejeitaDigitoVerificadorIncorreto(String valor) {
        ValidacaoException erro = assertThrows(ValidacaoException.class, () -> CartaoCreditoValidator.cartao(valor));
        assertEquals("Dígito verificador de cartão inválido", erro.getMessage());
        assertFalse(erro.getMessage().contains(valor));
    }
}
