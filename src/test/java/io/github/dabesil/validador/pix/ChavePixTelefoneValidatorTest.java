package io.github.dabesil.validador.pix;

import io.github.dabesil.validador.ValidacaoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChavePixTelefoneValidatorTest {
    @ParameterizedTest
    @ValueSource(strings = {"+5561912345678", "+5511987654321", "+14155552671", "+442079460123", "+123456789012345"})
    void aceitaFormatoInternacional(String telefone) {
        assertDoesNotThrow(() -> ChavePixTelefoneValidator.validar(telefone));
    }

    @ParameterizedTest
    @ValueSource(strings = {"5561912345678", "61912345678", "+55", "+5561", "+55912345678", "+556188888888",
            "+5500912345678", "+556191234567", "+55619123456789", "+5561a12345678", "+0123456789",
            "+1234567890123456", "+55 (61) 91234-5678"})
    void rejeitaFormatoInvalido(String telefone) {
        assertEquals("Informe o telefone no formato internacional completo",
                assertThrows(ValidacaoException.class, () -> ChavePixTelefoneValidator.validar(telefone)).getMessage());
    }

    @Test
    void exigeCampoPreenchido() {
        for (String telefone : new String[]{null, "", " \t"}) {
            assertEquals("Valor deve ser informado",
                    assertThrows(ValidacaoException.class, () -> ChavePixTelefoneValidator.validar(telefone)).getMessage());
        }
    }
}
