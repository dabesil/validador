package io.github.dabesil.validador.pix;

import io.github.dabesil.validador.ValidacaoException;
import io.github.dabesil.validador.CodigoErro;
import io.github.dabesil.validador.ValidadorUtils;
import io.github.dabesil.validador.documento.CnpjValidator;
import io.github.dabesil.validador.documento.CpfValidator;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Valida localmente códigos Pix estáticos e dinâmicos, sem consultar a cobrança. */
public final class PixCopiaEColaValidator {
    private static final String ERRO = "Pix Copia e Cola inválido";

    private PixCopiaEColaValidator() {}

    public static void validar(String codigo) {
        // Não aparar ou normalizar: o CRC depende dos bytes originais.
        ValidadorUtils.validarString(codigo);
        Map<String, String> raiz = lerCampos(codigo);

        // O primeiro objeto identifica a versão; o CRC deve ser o último.
        if (!codigo.startsWith("000201") || !"01".equals(raiz.get("00"))
                || codigo.length() < 8 || !codigo.substring(codigo.length() - 8, codigo.length() - 4).equals("6304")) {
            throw invalido();
        }
        exigirPadrao(raiz, "52", "[0-9]{4}");
        exigirValor(raiz, "53", "986");
        exigirValor(raiz, "58", "BR");
        exigirTexto(raiz, "59", 25);
        exigirTexto(raiz, "60", 15);
        if (raiz.containsKey("01")) exigirPadrao(raiz, "01", "11|12");
        if (raiz.containsKey("54")) {
            exigirPadrao(raiz, "54", "[0-9]+(\\.[0-9]{1,2})?");
            if (raiz.get("54").length() > 13) throw invalido();
        }

        // O identificador da transação fica em um template TLV próprio.
        String textoAdicionais = obrigatorio(raiz, "62");
        if (textoAdicionais.codePointCount(0, textoAdicionais.length()) > 29) throw invalido();
        Map<String, String> adicionais = lerCampos(textoAdicionais);
        exigirPadrao(adicionais, "05", "\\*\\*\\*|[A-Za-z0-9]{1,25}");

        // O template Pix pode estar em qualquer ID de 26 a 51; outros arranjos
        // podem coexistir. GUI é comparado sem distinção de maiúsculas.
        boolean encontrouPix = false;
        for (int id = 26; id <= 51; id++) {
            String conteudo = raiz.get(Integer.toString(id));
            if (conteudo == null) continue;
            Map<String, String> conta = lerCampos(conteudo);
            obrigatorio(conta, "00");
            if (!"br.gov.bcb.pix".equalsIgnoreCase(conta.get("00"))) continue;
            if (encontrouPix) throw invalido();
            encontrouPix = true;
            boolean temChave = conta.containsKey("01");
            boolean temUrl = conta.containsKey("25");
            if (temChave == temUrl) throw invalido();
            if (temUrl && (conta.containsKey("02") || conta.containsKey("03"))) throw invalido();
            if (temChave) validarChave(conta.get("01"));
            else validarLocation(conta.get("25"));
            if (conta.containsKey("02")) exigirTexto(conta, "02", 72);
            if (conta.containsKey("03")) exigirPadrao(conta, "03", "[0-9]{8}");
        }
        if (!encontrouPix) throw invalido();

        // Recorrência em templates Pix de 80 a 99 exige regras adicionais,
        // fora do escopo atual de QR estático e dinâmico comuns.
        for (int id = 80; id <= 99; id++) {
            String conteudo = raiz.get(Integer.toString(id));
            if (conteudo != null) {
                String gui = obrigatorio(lerCampos(conteudo), "00");
                if ("br.gov.bcb.pix".equalsIgnoreCase(gui)) throw invalido();
            }
        }

        // O campo 63 contém quatro dígitos hexadecimais calculados até 6304.
        String crcRecebido = obrigatorio(raiz, "63");
        if (!crcRecebido.matches("[0-9A-Fa-f]{4}")
                || Integer.parseInt(crcRecebido, 16) != crc16(codigo.substring(0, codigo.length() - 4))) {
            throw invalido();
        }
    }

    // Lê ID/tamanho de dois dígitos e avança por pontos de código Unicode,
    // mantendo cada subtemplate limitado ao valor declarado de seu pai.
    private static Map<String, String> lerCampos(String texto) {
        Map<String, String> campos = new LinkedHashMap<>();
        int pos = 0;
        while (pos < texto.length()) {
            if (texto.length() - pos < 4) throw invalido();
            String id = texto.substring(pos, pos + 2);
            String tamanho = texto.substring(pos + 2, pos + 4);
            if (!id.matches("[0-9]{2}") || !tamanho.matches("[0-9]{2}")) throw invalido();
            int quantidade = Integer.parseInt(tamanho);
            if (quantidade == 0) throw invalido();
            int inicio = pos + 4;
            if (texto.codePointCount(inicio, texto.length()) < quantidade) throw invalido();
            int fim = texto.offsetByCodePoints(inicio, quantidade);
            String valor = texto.substring(inicio, fim);
            if (valor.codePoints().anyMatch(c -> Character.isISOControl(c) || c >= 0xD800 && c <= 0xDFFF)) throw invalido();
            if (campos.putIfAbsent(id, valor) != null) throw invalido();
            pos = fim;
        }
        return campos;
    }

    // As chaves no BR Code já vêm sem máscara de CPF/CNPJ; os validadores
    // desses documentos conferem seus dígitos. UUID, telefone e e-mail são
    // reconhecidos localmente, sem consultar o DICT.
    private static void validarChave(String chave) {
        if (chave.length() > 77) throw invalido();
        try {
            if (chave.matches("[0-9]{11}")) CpfValidator.cpf(chave);
            else if (chave.matches("[A-Z0-9]{12}[0-9]{2}")) CnpjValidator.cnpj(chave);
            else if (chave.startsWith("+")) {
                ChavePixTelefoneValidator.validar(chave);
            }
            else if (chave.contains("@")) {
                if (!chave.equals(chave.toLowerCase(Locale.ROOT))) throw invalido();
                ChavePixEmailValidator.validar(chave);
            }
            else if (chave.matches("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}")) ChavePixAleatoriaValidator.validar(chave);
            else throw invalido();
        } catch (ValidacaoException e) {
            throw invalido();
        }
    }

    // Validar a sintaxe da location sem acesso à rede nem resolução de DNS.
    private static void validarLocation(String location) {
        if (location.length() > 77 || location.contains("://")) throw invalido();
        try {
            URI uri = new URI("https://" + location);
            if (uri.getHost() == null || !uri.getHost().contains(".") || uri.getHost().matches("[0-9.]+") || uri.getUserInfo() != null
                    || uri.getPort() != -1 || uri.getRawFragment() != null
                    || uri.getRawQuery() != null || uri.getRawPath() == null || uri.getRawPath().length() <= 1
                    || uri.getRawPath().endsWith("/")) {
                throw invalido();
            }
        } catch (URISyntaxException e) {
            throw invalido();
        }
    }

    // CRC-16/CCITT-FALSE: polinômio 0x1021, início 0xFFFF, sem reflexão
    // e sem XOR final. 6304 é incluído; o próprio valor de CRC não é.
    private static int crc16(String conteudo) {
        int crc = 0xFFFF;
        for (byte b : conteudo.getBytes(StandardCharsets.UTF_8)) {
            crc ^= (b & 0xFF) << 8;
            for (int bit = 0; bit < 8; bit++) {
                crc = ((crc & 0x8000) != 0 ? (crc << 1) ^ 0x1021 : crc << 1) & 0xFFFF;
            }
        }
        return crc;
    }

    private static String obrigatorio(Map<String, String> campos, String id) {
        String valor = campos.get(id);
        if (valor == null || valor.isBlank()) throw invalido();
        return valor;
    }

    private static void exigirValor(Map<String, String> campos, String id, String esperado) {
        if (!esperado.equals(obrigatorio(campos, id))) throw invalido();
    }

    private static void exigirPadrao(Map<String, String> campos, String id, String padrao) {
        if (!obrigatorio(campos, id).matches(padrao)) throw invalido();
    }

    private static void exigirTexto(Map<String, String> campos, String id, int maximo) {
        String valor = obrigatorio(campos, id);
        if (valor.codePointCount(0, valor.length()) > maximo) throw invalido();
    }

    private static ValidacaoException invalido() {
        return new ValidacaoException(CodigoErro.PIX_COPIA_E_COLA_INVALIDO, ERRO);
    }
}
