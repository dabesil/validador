package io.github.dabesil.validador;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorUtilsTest {
    @Test
    void removerMascaraPreservaDadosECaracteresNaoIndicados() {
        assertEquals("12345678909", ValidadorUtils.removerMascara("123.456.789-09"));
        assertEquals("12ABC34501DE35", ValidadorUtils.removerMascara("12.ABC.345/01DE-35"));
        assertEquals("+5585999991234", ValidadorUtils.removerMascara("+55 (85) 99999-1234"));
        assertEquals("123a456", ValidadorUtils.removerMascara("123.a 456"));
        assertEquals("123@456", ValidadorUtils.removerMascara("123@456"));
        assertEquals("123456", ValidadorUtils.removerMascara(" 123\t456\u00a0"));
        assertEquals("123456", ValidadorUtils.removerMascara("123456"));
        assertThrows(ValidacaoException.class, () -> ValidadorUtils.removerMascara(null));
        assertThrows(ValidacaoException.class, () -> ValidadorUtils.removerMascara(""));
        assertThrows(ValidacaoException.class, () -> ValidadorUtils.removerMascara("  "));
    }

    @Test
    void campoObrigatorio() {
        assertThrows(ValidacaoException.class, () -> ValidadorUtils.validarString(null));
        assertThrows(ValidacaoException.class, () -> ValidadorUtils.validarString(""));
        assertThrows(ValidacaoException.class, () -> ValidadorUtils.validarString(" \t"));
        assertDoesNotThrow(() -> ValidadorUtils.validarString(" 1 "));
    }

    @Test
    void digitosSaoAsciiESemMascara() {
        assertDoesNotThrow(() -> ValidadorUtils.validarApenasDigitos("0123456789"));
        for (String valor : new String[]{"12a", "12-3", "12 3", "１２３", ""}) {
            assertThrows(ValidacaoException.class, () -> ValidadorUtils.validarApenasDigitos(valor));
        }
    }

    @Test
    void alfanumericoAceitaSomenteAscii() {
        assertDoesNotThrow(() -> ValidadorUtils.validarAlfanumericoAscii("aZ019"));
        for (String valor : new String[]{"á1", "AB-12", "AB 12"}) {
            assertThrows(ValidacaoException.class, () -> ValidadorUtils.validarAlfanumericoAscii(valor));
        }
    }

    @Test
    void tamanhosELimites() {
        assertDoesNotThrow(() -> ValidadorUtils.validarTamanho("abc", 3));
        assertThrows(ValidacaoException.class, () -> ValidadorUtils.validarTamanho("abc", 2));
        assertDoesNotThrow(() -> ValidadorUtils.validarTamanhoEntre("ab", 2, 3));
        assertDoesNotThrow(() -> ValidadorUtils.validarTamanhoEntre("abc", 2, 3));
        assertThrows(ValidacaoException.class, () -> ValidadorUtils.validarTamanhoEntre("a", 2, 3));
        assertThrows(ValidacaoException.class, () -> ValidadorUtils.validarTamanhoEntre("abcd", 2, 3));
        assertThrows(IllegalArgumentException.class, () -> ValidadorUtils.validarTamanho("a", -1));
        assertThrows(IllegalArgumentException.class, () -> ValidadorUtils.validarTamanhoEntre("a", 3, 2));
    }

    @Test
    void sequenciaRepetida() {
        assertThrows(ValidacaoException.class, () -> ValidadorUtils.validarNaoRepetido("11111111111"));
        assertThrows(ValidacaoException.class, () -> ValidadorUtils.validarNaoRepetido("1"));
        assertDoesNotThrow(() -> ValidadorUtils.validarNaoRepetido("11111111112"));
    }
}
