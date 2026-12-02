package io.github.dabesil.validador.pix;

import io.github.dabesil.validador.ValidacaoException;
import io.github.dabesil.validador.Validador;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class PixCopiaEColaValidatorTest {
    // Vetores das seções 2.6.3 e 2.7.2 do Manual de Padrões para Iniciação do Pix.
    private static final String ESTATICO = "00020126580014br.gov.bcb.pix0136123e4567-e12b-12d1-a456-426655440000"
            + "5204000053039865802BR5913Fulano de Tal6008BRASILIA62070503***63041D3D";
    private static final String DINAMICO = "00020101021226700014br.gov.bcb.pix2548pix.example.com/8b3da2f39a4140d1a91abd93113bd441"
            + "5204000053039865802BR5913Fulano de Tal6008BRASILIA62070503***630464E4";
    @Test
    void aceitaExemplosOficiais() {
        assertDoesNotThrow(() -> PixCopiaEColaValidator.validar(ESTATICO));
        assertDoesNotThrow(() -> PixCopiaEColaValidator.validar(DINAMICO));
        assertTrue(Validador.pixCopiaECola(ESTATICO).valido());
        assertTrue(Validador.pixCopiaECola(DINAMICO).valido());
    }

    @Test
    void locationNoLimiteEExcessoDeComprimento() {
        assertDoesNotThrow(() -> PixCopiaEColaValidator.validar(comLocation("pix.example.com/" + "a".repeat(61))));
        // O limite de 99 caracteres do template também impede uma URL de 78.
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(comLocation("pix.example.com/" + "a".repeat(62))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"pix.example.com/", "192.0.2.1/token", "https://pix.example.com/token",
            "pix.example.com:443/token", "pix.example.com/token?x=1", "pix.example.com/token#frag"})
    void rejeitaLocationForaDoPerfilLocal(String location) {
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(comLocation(location)));
    }

    @Test
    void rejeitaSubcamposDeChaveEstaticaEmLocationDinamica() {
        String location = "pix.exemplo/token";
        String conta = "0014br.gov.bcb.pix25" + String.format("%02d", location.length()) + location + "0205teste";
        String malformado = comCrc(DINAMICO.replace("26700014br.gov.bcb.pix2548pix.example.com/8b3da2f39a4140d1a91abd93113bd441",
                "26" + String.format("%02d", conta.length()) + conta));
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(malformado));
    }

    @Test
    void rejeitaTemplatesSemGuiEOversizeDeAdicionais() {
        String semGui = ESTATICO.replace("52040000", "27050101a52040000");
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(comCrc(semGui)));
        String semGui80 = ESTATICO.replace("63041D3D", "80050101a63041D3D");
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(comCrc(semGui80)));
        String excessivo = ESTATICO.replace("62070503***", "62310503***0120abcdefghijklmnopqrst");
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(comCrc(excessivo)));
    }

    @Test
    void validaTemplatePixForaDoId26EGuiSemDiferencaDeCaixa() {
        assertDoesNotThrow(() -> PixCopiaEColaValidator.validar(comCrc(ESTATICO.replace("2658", "2758")
                .replace("br.gov.bcb.pix", "BR.GOV.BCB.PIX"))));
    }

    @Test
    void aceitaNomeUnicodeECalculaCrcDosBytesOriginais() {
        assertDoesNotThrow(() -> PixCopiaEColaValidator.validar(comCrc(ESTATICO.replace("5913Fulano de Tal", "5904José"))));
    }

    @Test
    void rejeitaUnicodeMalformado() {
        String isolado = ESTATICO.replace("5913Fulano de Tal", "5901\uD800");
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(comCrc(isolado)));
    }

    @Test
    void campoValorAceitaAteTrezeCaracteres() {
        assertDoesNotThrow(() -> PixCopiaEColaValidator.validar(comCrc(ESTATICO.replace("5802BR", "541312345678901235802BR"))));
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(comCrc(ESTATICO.replace("5802BR", "5414123456789012345802BR"))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"52998224725", "12ABC34501DE35", "+5585999991234", "nome+pix@exemplo.com"})
    void aceitaFormatosDeChaveEstatica(String chave) {
        assertDoesNotThrow(() -> PixCopiaEColaValidator.validar(comChave(chave)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"52998224726", "12ABC34501DE36", "nome%erro@exemplo.com", "nome&erro@exemplo.com", "nome@-exemplo.com", "nao-e-chave"})
    void rejeitaChaveEstaticaInvalida(String chave) {
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(comChave(chave)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"+5561912345678", "+5511987654321", "+14155552671", "+442079460123"})
    void aceitaTelefoneInternacional(String telefone) {
        assertDoesNotThrow(() -> PixCopiaEColaValidator.validar(comChave(telefone)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"+55", "+5561", "+55912345678", "+556188888888", "+5500912345678",
            "+556191234567", "+55619123456789", "+5561a12345678", "+0123456789", "+1234567890123456"})
    void rejeitaTelefoneBrasileiroIncompletoOuFormatoInternacionalInvalido(String telefone) {
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(comChave(telefone)));
    }

    @Test
    void rejeitaNulo() {
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t", "000201", "0002016304FFFF"})
    void rejeitaVazioOuTruncado(String valor) {
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(valor));
    }

    @Test
    void rejeitaAlteracaoCrcIncorretoOuCampoAposCrc() {
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(ESTATICO.replace("BRASILIA", "BRASILIa")));
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(ESTATICO.replace("1D3D", "1D3E")));
        assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(ESTATICO + "010211"));
    }

    @Test
    void rejeitaCamposEComprimentosInvalidosMesmoComCrcRecalculado() {
        String[] invalidos = {
                ESTATICO.replace("5303986", ""),
                ESTATICO.replace("5802BR", "5802BR5802BR"),
                ESTATICO.replace("2658", "2659"),
                ESTATICO.replace("br.gov.bcb.pix", "br.gov.bcb.xxx"),
                ESTATICO.replace("62070503***", "62070503???"),
                DINAMICO.replace("pix.example.com/", "pix.example com/"),
                ESTATICO.replace("5303986", "5303840")
        };
        for (String valor : invalidos) {
            ValidacaoException erro = assertThrows(ValidacaoException.class, () -> PixCopiaEColaValidator.validar(comCrc(valor)));
            assertEquals("Pix Copia e Cola inválido", erro.getMessage());
        }
    }

    // Gerador de CRC apenas para que testes de estrutura não falhem antes por CRC.
    private static String comCrc(String codigo) {
        String conteudo = codigo.substring(0, codigo.length() - 4);
        int crc = 0xFFFF;
        for (byte b : conteudo.getBytes(StandardCharsets.UTF_8)) {
            crc ^= (b & 0xff) << 8;
            for (int i = 0; i < 8; i++) crc = ((crc << 1) ^ ((crc & 0x8000) != 0 ? 0x1021 : 0)) & 0xffff;
        }
        return conteudo + String.format("%04X", crc);
    }

    private static String comChave(String chave) {
        String campoChave = "01" + String.format("%02d", chave.length()) + chave;
        String conta = "0014br.gov.bcb.pix" + campoChave;
        return comCrc(ESTATICO.replace("26580014br.gov.bcb.pix0136123e4567-e12b-12d1-a456-426655440000",
                "26" + String.format("%02d", conta.length()) + conta));
    }

    private static String comLocation(String location) {
        String conta = "0014br.gov.bcb.pix25" + String.format("%02d", location.length()) + location;
        return comCrc(DINAMICO.replace("26700014br.gov.bcb.pix2548pix.example.com/8b3da2f39a4140d1a91abd93113bd441",
                "26" + String.format("%02d", conta.length()) + conta));
    }
}
