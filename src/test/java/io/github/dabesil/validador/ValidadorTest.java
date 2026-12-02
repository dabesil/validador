package io.github.dabesil.validador;

import io.github.dabesil.validador.pix.TipoChavePix;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidadorTest {
    @Test
    void todasAsOperacoesRetornamResultadosETrabalhamSemExcecaoDeDados() {
        assertTrue(Validador.cpf("52998224725").valido());
        assertTrue(Validador.cnpj("12ABC34501DE35").valido());
        assertTrue(Validador.placaAntiga("ABC-1234").valido());
        assertTrue(Validador.placaMercosul("ABC1D23").valido());
        assertEquals("MERCOSUL", Validador.placa("abc1d23").tipo());
        assertTrue(Validador.email("nome+teste@exemplo.com").valido());
        assertTrue(Validador.cartaoCredito("4111 1111 1111 1111").valido());
        assertTrue(Validador.chavePix("+5561912345678", TipoChavePix.TELEFONE).valido());
        assertEquals(CodigoErro.PIX_COPIA_E_COLA_INVALIDO, Validador.pixCopiaECola("codigo").codigo());
    }

    @Test
    void errosEspecificosESemVazamentoForaDaChavePix() {
        assertEquals(CodigoErro.CAMPO_OBRIGATORIO, Validador.cpf(null).codigo());
        assertEquals(CodigoErro.FORMATO_INVALIDO, Validador.cpf("529/982/247-25").codigo());
        assertEquals(CodigoErro.DIGITO_VERIFICADOR_INVALIDO, Validador.cpf("52998224726").codigo());
        assertEquals(CodigoErro.SEQUENCIA_REPETIDA, Validador.cpf("11111111111").codigo());
        assertEquals(CodigoErro.COMPRIMENTO_INVALIDO, Validador.cartaoCredito("123").codigo());
        assertEquals(CodigoErro.PLACA_NAO_RECONHECIDA, Validador.placa("AB12345").codigo());
        assertNull(Validador.cpf("52998224725").chave());
        assertFalse(Validador.cpf("52998224726").mensagem().contains("52998224726"));
    }

    @Test
    void perfilDeEmailUsual() {
        for (String email : new String[]{"@x.com", "a@", "a b@x.com", "a..b@x.com", "á@x.com", "a@@x"}) {
            assertEquals(CodigoErro.FORMATO_INVALIDO, Validador.email(email).codigo());
        }
        assertEquals(CodigoErro.CAMPO_OBRIGATORIO, Validador.email(" ").codigo());
    }

    @Test
    void todasAsOperacoesTratamEntradasObrigatorias() {
        for (String valor : new String[]{null, "", " \t"}) {
            assertEquals(CodigoErro.CAMPO_OBRIGATORIO, Validador.cpf(valor).codigo());
            assertEquals(CodigoErro.CAMPO_OBRIGATORIO, Validador.cnpj(valor).codigo());
            assertEquals(CodigoErro.CAMPO_OBRIGATORIO, Validador.placaAntiga(valor).codigo());
            assertEquals(CodigoErro.CAMPO_OBRIGATORIO, Validador.placaMercosul(valor).codigo());
            assertEquals(CodigoErro.CAMPO_OBRIGATORIO, Validador.placa(valor).codigo());
            assertEquals(CodigoErro.CAMPO_OBRIGATORIO, Validador.email(valor).codigo());
            assertEquals(CodigoErro.CAMPO_OBRIGATORIO, Validador.cartaoCredito(valor).codigo());
            assertEquals(CodigoErro.CAMPO_OBRIGATORIO, Validador.pixCopiaECola(valor).codigo());
            assertEquals(CodigoErro.CAMPO_OBRIGATORIO, Validador.chavePix(valor).codigo());
            for (TipoChavePix tipo : TipoChavePix.values()) {
                assertEquals(CodigoErro.CAMPO_OBRIGATORIO, Validador.chavePix(valor, tipo).codigo());
            }
        }
    }
}
