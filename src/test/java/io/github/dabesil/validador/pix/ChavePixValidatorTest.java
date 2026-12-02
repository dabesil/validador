package io.github.dabesil.validador.pix;

import io.github.dabesil.validador.CodigoErro;
import io.github.dabesil.validador.ValidacaoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class ChavePixValidatorTest {
    @Test
    void aceitaOsCincoTiposEIdentificaMascara() {
        verificar("529.982.247-25", TipoChavePix.CPF);
        verificar("12.ABC.345/01DE-35", TipoChavePix.CNPJ);
        verificar("+5561912345678", TipoChavePix.TELEFONE);
        verificar("Pessoa+Pix@EXEMPLO.COM", TipoChavePix.EMAIL);
        verificar("123e4567-e12b-12d1-a456-426655440000", TipoChavePix.ALEATORIA);
    }

    private void verificar(String valor, TipoChavePix tipo) {
        var auto = ChavePixValidator.validar(valor);
        assertTrue(auto.valido());
        assertEquals(tipo.name(), auto.tipo());
        assertEquals(valor, auto.chave());
        assertTrue(ChavePixValidator.validar(valor, tipo).valido());
    }

    @Test
    void cpfDeOnzeDigitosInvalidoPreservaTipoEErro() {
        var resultado = ChavePixValidator.validar("52998224726");
        assertFalse(resultado.valido());
        assertEquals("CPF", resultado.tipo());
        assertEquals("52998224726", resultado.chave());
        assertEquals(CodigoErro.DIGITO_VERIFICADOR_INVALIDO, resultado.codigo());
        assertEquals("Dígito verificador de CPF inválido", resultado.mensagem());
    }

    @Test
    void entradaObrigatoriaETipoDesconhecido() {
        assertEquals(CodigoErro.CAMPO_OBRIGATORIO, ChavePixValidator.validar(null).codigo());
        assertEquals(CodigoErro.CAMPO_OBRIGATORIO, ChavePixValidator.validar("  ").codigo());
        assertEquals(CodigoErro.TIPO_PIX_NAO_IDENTIFICADO, ChavePixValidator.validar("texto").codigo());
        assertNull(ChavePixValidator.validar("texto").tipo());
        assertThrows(NullPointerException.class, () -> ChavePixValidator.validar("x", null));
    }

    @Test
    void emailDictPossuiLimiteEConverteMaiusculas() {
        assertDoesNotThrow(() -> ChavePixEmailValidator.validar("A".repeat(71) + "@x.com"));
        assertThrows(ValidacaoException.class, () -> ChavePixEmailValidator.validar("a".repeat(72) + "@x.com"));
        assertThrows(ValidacaoException.class, () -> ChavePixEmailValidator.validar("x%@exemplo.com"));
        assertThrows(ValidacaoException.class, () -> ChavePixEmailValidator.validar("x&y@exemplo.com"));
        assertThrows(ValidacaoException.class, () -> ChavePixEmailValidator.validar("x@-exemplo.com"));
        assertThrows(ValidacaoException.class, () -> ChavePixEmailValidator.validar("x @exemplo.com"));
        assertThrows(ValidacaoException.class, () -> ChavePixEmailValidator.validar("K@exemplo.com"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"123e4567-e12b-12d1-a456-42665544000", "123e4567-e12b-12d1-a456-42665544000g", "123e4567e-12b-12d1-a456-426655440000"})
    void rejeitaChaveAleatoriaMalformada(String chave) {
        assertThrows(ValidacaoException.class, () -> ChavePixAleatoriaValidator.validar(chave));
    }

    @Test
    void chaveIdentificadaInvalidaPreservaTipo() {
        var cnpj = ChavePixValidator.validar("12ABC34501DE36");
        assertEquals("CNPJ", cnpj.tipo());
        assertEquals(CodigoErro.DIGITO_VERIFICADOR_INVALIDO, cnpj.codigo());
        var email = ChavePixValidator.validar("x@-y");
        assertEquals("EMAIL", email.tipo());
        assertEquals(CodigoErro.FORMATO_INVALIDO, email.codigo());
        assertEquals("ALEATORIA", ChavePixValidator.validar("123e4567-e12b-12d1-a456-42665544000g").tipo());
    }
}
