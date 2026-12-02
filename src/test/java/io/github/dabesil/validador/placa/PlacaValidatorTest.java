package io.github.dabesil.validador.placa;

import io.github.dabesil.validador.ValidacaoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PlacaValidatorTest {
    @ParameterizedTest
    @ValueSource(strings = {"ABC-1234", "ABC1234", "abc-1234", "aBc1234"})
    void reconhecePlacaAntiga(String placa) {
        assertDoesNotThrow(() -> PlacaAntigaValidator.placa(placa));
        assertEquals(TipoPlaca.ANTIGA, PlacaValidator.placa(placa));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ABC1D23", "abc1d23", "aBc1D23"})
    void reconhecePlacaMercosul(String placa) {
        assertDoesNotThrow(() -> PlacaMercosulValidator.placa(placa));
        assertEquals(TipoPlaca.MERCOSUL, PlacaValidator.placa(placa));
    }

    @ParameterizedTest
    @ValueSource(strings = {"AB-C1234", "ABC1-234", "ABC--1234", "ABC/1234", "ABC 1234",
            "AB12345", "ABC123", "ABC12345", "ÁBC1234", "ABC１２３４", "ABC1D23"})
    void rejeitaPlacaAntigaForaDoFormato(String placa) {
        assertThrows(ValidacaoException.class, () -> PlacaAntigaValidator.placa(placa));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ABC-D123", "ABC1- D23", "ABC1D2", "ABC1D234", "AB11D23", "ABCDD23",
            "ABC1223", "ABC1D2A", "ÁBC1D23", "ABC１D23", "ABC-1234"})
    void rejeitaPlacaMercosulForaDoFormato(String placa) {
        assertThrows(ValidacaoException.class, () -> PlacaMercosulValidator.placa(placa));
    }

    @ParameterizedTest
    @ValueSource(strings = {"AB-C1234", "ABC1-D23", " ABC1234", "ABC1234 ", "ABC_1234"})
    void erroDeDeteccaoMostraFormatosSemExporEntrada(String placa) {
        ValidacaoException erro = assertThrows(ValidacaoException.class, () -> PlacaValidator.placa(placa));
        assertEquals("Informe uma placa ABC-1234 ou ABC1D23", erro.getMessage());
    }

    @Test
    void camposObrigatoriosEmTodosValidadores() {
        for (String valor : new String[]{null, "", " \t"}) {
            assertEquals("Valor deve ser informado", assertThrows(ValidacaoException.class,
                    () -> PlacaAntigaValidator.placa(valor)).getMessage());
            assertEquals("Valor deve ser informado", assertThrows(ValidacaoException.class,
                    () -> PlacaMercosulValidator.placa(valor)).getMessage());
            assertEquals("Valor deve ser informado", assertThrows(ValidacaoException.class,
                    () -> PlacaValidator.placa(valor)).getMessage());
        }
    }
}
