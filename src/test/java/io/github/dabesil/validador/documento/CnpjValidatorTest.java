package io.github.dabesil.validador.documento;

import io.github.dabesil.validador.ValidacaoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class CnpjValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"01.633.583/0001-50", "01633583000150", "12.ABC.345/01DE-35", "12ABC34501DE35",
            "12.abc.345/01de-35", "12abc34501de35"})
    void aceitaCnpjValido(String cnpj) {
        assertDoesNotThrow(() -> CnpjValidator.cnpj(cnpj));
    }

    @Test
    void rejeitaNulo() {
        assertThrows(ValidacaoException.class, () -> CnpjValidator.cnpj(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "\t", "12ABC34501DE3", "12ABC34501DE350"})
    void rejeitaCampoVazioOuTamanhoIncorreto(String cnpj) {
        assertThrows(ValidacaoException.class, () -> CnpjValidator.cnpj(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {"00000000000000", "11111111111111", "99999999999999"})
    void rejeitaSequenciasRepetidas(String cnpj) {
        assertThrows(ValidacaoException.class, () -> CnpjValidator.cnpj(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12ABC34501DE45", "12ABC34501DE36", "12ABC34501DE3A"})
    void rejeitaDigitosVerificadoresIncorretos(String cnpj) {
        ValidacaoException erro = assertThrows(ValidacaoException.class, () -> CnpjValidator.cnpj(cnpj));
        assertFalse(erro.getMessage().contains(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12@BC34501DE63", "!2ABC34501DE67"})
    void rejeitaCaracteresNaoAlfanumericosMesmoComDvsCompativeis(String cnpj) {
        assertThrows(ValidacaoException.class, () -> CnpjValidator.cnpj(cnpj));
    }

    @Test
    void distingueFormatoDeDigitoVerificador() {
        assertEquals("Formato de CNPJ inválido",
                assertThrows(ValidacaoException.class, () -> CnpjValidator.cnpj("12ABC34501DE3A")).getMessage());
        assertEquals("Dígito verificador do CNPJ inválido",
                assertThrows(ValidacaoException.class, () -> CnpjValidator.cnpj("12ABC34501DE36")).getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"12/ABC/345/01DE-35", "12.ABC.345/01DE35", "12-ABC.345/01DE-35", "12 ABC 345 01DE 35"})
    void rejeitaMascarasIncorretas(String cnpj) {
        assertEquals("Formato de CNPJ inválido", assertThrows(ValidacaoException.class, () -> CnpjValidator.cnpj(cnpj)).getMessage());
    }
}
