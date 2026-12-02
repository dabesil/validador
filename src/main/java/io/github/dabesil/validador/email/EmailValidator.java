package io.github.dabesil.validador.email;

import io.github.dabesil.validador.ValidadorUtils;
import io.github.dabesil.validador.ValidacaoException;

public final class EmailValidator {
    /* F05: validar o perfil ASCII usual documentado, com uma única arroba,
       partes local e domínio não vazias, sem espaços internos, aceitando +. */

    private EmailValidator() {}

    /** Perfil ASCII usual: local com pontos internos e domínio com rótulos DNS. */
    public static void validar(String email) {
        ValidadorUtils.validarString(email);
        if (!email.matches("[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@[A-Za-z0-9]([A-Za-z0-9-]{0,61}[A-Za-z0-9])?(\\.[A-Za-z0-9]([A-Za-z0-9-]{0,61}[A-Za-z0-9])?)*")) {
            throw new ValidacaoException("Formato de e-mail inválido");
        }
    }
}
