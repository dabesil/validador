package io.github.dabesil.validador.documento;

import io.github.dabesil.validador.ValidacaoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CpfValidatorTest {
    @ParameterizedTest
    @ValueSource(strings = {"52998224725", "529.982.247-25", "12345678909", "11144477735"})
    void aceitaCpfValidoComESemMascara(String cpf) {
        assertDoesNotThrow(() -> CpfValidator.cpf(cpf));
    }

    @Test
    void rejeitaNulo() {
        assertThrows(ValidacaoException.class, () -> CpfValidator.cpf(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t"})
    void rejeitaCampoVazio(String cpf) {
        assertThrows(ValidacaoException.class, () -> CpfValidator.cpf(cpf));
    }

    @ParameterizedTest
    @ValueSource(strings = {"5299822472", "529982247250", "5299822472a", "５２９９８２２４７２５"})
    void rejeitaComprimentoOuCaracteresInvalidos(String cpf) {
        assertThrows(ValidacaoException.class, () -> CpfValidator.cpf(cpf));
    }

    @ParameterizedTest
    @ValueSource(strings = {"00000000000", "11111111111", "22222222222", "33333333333", "44444444444",
            "55555555555", "66666666666", "77777777777", "88888888888", "99999999999"})
    void rejeitaDigitosRepetidos(String cpf) {
        assertThrows(ValidacaoException.class, () -> CpfValidator.cpf(cpf));
    }

    @ParameterizedTest
    @ValueSource(strings = {"52998224735", "52998224726"})
    void rejeitaCadaDigitoVerificadorAlteradoSemExporCpf(String cpf) {
        ValidacaoException erro = assertThrows(ValidacaoException.class, () -> CpfValidator.cpf(cpf));
        assertEquals("Dígito verificador de CPF inválido", erro.getMessage());
        assertFalse(erro.getMessage().contains(cpf));
    }

    @ParameterizedTest
    @ValueSource(strings = {"529/982/247-25", "529.982.24725", "529-982.247-25", "529 982 247 25"})
    void rejeitaMascaraIncorretaMesmoComDigitosValidos(String cpf) {
        assertEquals("Formato de CPF inválido", assertThrows(ValidacaoException.class, () -> CpfValidator.cpf(cpf)).getMessage());
    }
}
