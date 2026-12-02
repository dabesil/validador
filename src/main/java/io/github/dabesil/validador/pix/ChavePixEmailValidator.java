package io.github.dabesil.validador.pix;

import io.github.dabesil.validador.ValidacaoException;
import io.github.dabesil.validador.ValidadorUtils;
import java.util.Locale;

public final class ChavePixEmailValidator {
    /* F10: converter o e-mail para minúsculas e aplicar o perfil de e-mail do
       DICT, limitado a 77 caracteres; não confundir com a validação geral F05. */
    private ChavePixEmailValidator() {}
    public static void validar(String email) {
        ValidadorUtils.validarString(email);
        String normalizado = email.toLowerCase(Locale.ROOT);
        if (!email.chars().allMatch(c -> c < 128) || normalizado.length() > 77 || !normalizado.matches("[a-z0-9.!#$'*+/=?^_`{|}~-]+@[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?)*")) {
            throw new ValidacaoException("Formato de e-mail Pix inválido");
        }
    }
}
