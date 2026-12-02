# Validadores

Os validadores descritos estão disponíveis pela fachada `Validador`. As operações são locais e não confirmam registro, titularidade, situação cadastral, entrega de e-mail, autorização de cartão ou vigência de cobrança. A implementação de Pix Copia e Cola tem limitações indicadas na seção F13.

## Contrato comum

A fachada retorna `ResultadoValidacao`, com `valido()`, `codigo()`, `mensagem()`, `tipo()` e `chave()`. O código de sucesso é `OK`; detectores informam `tipo()` quando reconhecem o formato. `null`, vazio e espaços retornam `CAMPO_OBRIGATORIO`. As mensagens não incluem a entrada. Por solicitação específica, `chave()` preserva a chave Pix original; nos demais resultados é `null`. Assim, não registre resultados Pix completos em logs sem tratar dados sensíveis. As máscaras são específicas de cada validador. As classes de validador continuam disponíveis e lançam `ValidacaoException`, que expõe `codigo()`.

Além de `OK` e `CAMPO_OBRIGATORIO`, os métodos podem retornar:

| Método da fachada | Códigos de falha adicionais |
| --- | --- |
| `cpf`, `cnpj` | `FORMATO_INVALIDO`, `SEQUENCIA_REPETIDA`, `DIGITO_VERIFICADOR_INVALIDO` |
| `placaAntiga`, `placaMercosul`, `email` | `FORMATO_INVALIDO` |
| `placa` | `PLACA_NAO_RECONHECIDA` |
| `cartaoCredito` | `FORMATO_INVALIDO`, `COMPRIMENTO_INVALIDO`, `DIGITO_VERIFICADOR_INVALIDO` |
| `chavePix` CPF/CNPJ | códigos do validador correspondente |
| `chavePix` telefone | `TELEFONE_PIX_INTERNACIONAL_OBRIGATORIO` |
| `chavePix` e-mail/aleatória | `FORMATO_INVALIDO` |
| `chavePix` detecção | códigos acima e `TIPO_PIX_NAO_IDENTIFICADO` |
| `pixCopiaECola` | `PIX_COPIA_E_COLA_INVALIDO` |

## F01 — CPF (`CpfValidator`)

Aceita 11 algarismos ASCII ou a máscara `XXX.XXX.XXX-XX`. Rejeita comprimento, caracteres e máscara incorretos, além de sequências de um único algarismo repetido. Formato inválido e dígito verificador incorreto têm códigos distintos.

Para calcular cada DV, multiplicar os algarismos pelos pesos e somar os produtos. Para o primeiro DV, usar os nove primeiros algarismos e pesos 10 a 2; para o segundo, usar os nove algarismos e o primeiro DV, com pesos 11 a 2. Em cada etapa, `r = soma mod 11`; o DV é `0` quando `r < 2` e `11 − r` nos demais casos. Comparar os dois DVs calculados com os informados. Testar CPF válido com e sem máscara, DV alterado, repetidos, máscara deslocada e entrada curta.

## F02 — CNPJ (`CnpjValidator`)

Aceita 12 posições alfanuméricas seguidas de dois DVs numéricos, sem máscara ou em `XX.XXX.XXX/XXXX-XX`. A forma numérica é um caso particular. Letras ASCII são normalizadas para maiúsculas antes do cálculo; posições ou caracteres indevidos são rejeitados.

Para cada caractere da base, usar seu valor ASCII menos 48; por exemplo, `A = 65 − 48 = 17`. Para o primeiro DV, multiplicar os 12 valores, da esquerda para a direita, pelos pesos `5,4,3,2,9,8,7,6,5,4,3,2`. Para o segundo, acrescentar o primeiro DV calculado e usar `6,5,4,3,2,9,8,7,6,5,4,3,2`. Em cada etapa, `r = soma dos produtos mod 11`; o DV é `0` se `r < 2`, caso contrário `11 − r`. Comparar ambos com os DVs recebidos. Testar exemplos oficiais numéricos e alfanuméricos, máscaras, letras e DV alterado. Fonte: [manual de cálculo da Receita Federal](https://www.gov.br/receitafederal/pt-br/centrais-de-conteudo/publicacoes/documentos-tecnicos/cnpj/manual-dv-cnpj.pdf).

## F03 — Placa antiga (`PlacaAntigaValidator`)

Aceita `ABC-1234` e `ABC1234`, com letras ASCII maiúsculas ou minúsculas. São três letras seguidas de quatro dígitos; o hífen é opcional apenas entre esses grupos. A forma não comprova que a placa foi emitida.

`PlacaAntigaValidator.placa(valor)` retorna normalmente quando válido e lança `ValidacaoException` quando inválido. Entrada obrigatória usa `Valor deve ser informado`; formato inválido usa `Formato de placa antiga inválido`.

## F04 — Placa Mercosul (`PlacaMercosulValidator`)

Aceita `ABC1D23`, também em minúsculas: três letras, um dígito, uma letra e dois dígitos, todos ASCII, sem separador.

`PlacaMercosulValidator.placa(valor)` retorna normalmente quando válido e lança `ValidacaoException` em falha, com `Valor deve ser informado` ou `Formato de placa Mercosul inválido`.

## F05 — E-mail (`EmailValidator`)

Aceita endereços ASCII usuais com uma única `@`, parte local e domínio não vazios, sem espaços, inclusive `nome+etiqueta@exemplo.com`. Na parte local, aceita letras, números, `` !#$%&'*+/=?^_`{|}~- `` e pontos apenas entre grupos não vazios. O domínio aceita rótulos de letras, números e hífens, sem hífen nas extremidades, separados por pontos. Não é um validador completo da RFC 5322 nem comprova entrega.

## F06 — Cartão de crédito (`CartaoCreditoValidator`)

Aceita de 12 a 19 dígitos após normalização, com espaços simples ou hífens entre grupos. Rejeita separadores nas pontas, consecutivos ou caracteres inesperados. Formato, comprimento e DV inválidos têm códigos distintos.

Luhn: da direita para a esquerda, incluindo o DV, dobrar o segundo dígito e depois um sim e outro não. Se o produto exceder 9, subtrair 9. Somar os valores transformados e os não transformados: a verificação passa quando `soma mod 10 = 0`. Testar número de teste conhecido, DV alterado, limites 11/12/19/20, separadores aceitos e inválidos. Luhn não comprova emissão nem autorização.

`CartaoCreditoValidator.cartao(valor)` retorna normalmente quando válido; em falha lança `ValidacaoException` com código e mensagem distintos para campo obrigatório, formato, comprimento e dígito verificador.

## F07 — Chave Pix CPF (`ChavePixCpfValidator`)

Aceita CPF com ou sem máscara e reutiliza F01, inclusive o erro específico de DV. O DICT armazena CPF sem pontuação; a aceitação de máscara aqui é uma conveniência de entrada.

## F08 — Chave Pix CNPJ (`ChavePixCnpjValidator`)

Aceita CNPJ numérico e alfanumérico com ou sem máscara e reutiliza F02, preservando o erro de DV. O [Manual de Padrões para Iniciação do Pix](https://www.bcb.gov.br/content/estabilidadefinanceira/pix/Regulamento_Pix/II_ManualdePadroesparaIniciacaodoPix.pdf), seção 2.5.1, apresenta exemplos dos dois formatos no BR Code. A validação local não comprova que a chave esteja registrada ou seja aceita por uma integração DICT específica.

## F09 — Chave Pix telefone (`ChavePixTelefoneValidator`)

Aceita a forma internacional com `+` e até 15 dígitos, com primeiro dígito diferente de zero. Sem `+` ou com formato inválido, a mensagem pede o formato internacional completo. A identificação real de um código de país requer tabela atualizada e não pode ser inferida apenas pelo comprimento. Fonte: [manual do DICT](https://www.bcb.gov.br/content/estabilidadefinanceira/pix/Regulamento_Pix/versoes_futuras/X_ManualOperacionaldoDICT-versao8-2.pdf).

`ChavePixTelefoneValidator.validar(valor)` lança `ValidacaoException` em caso de falha. Para `+55`, exige DDD de dois dígitos com primeiro diferente de zero e celular de nove dígitos iniciado por `9`. Para outros prefixos, verifica somente a estrutura genérica internacional; não valida a atribuição de DDIs ou DDDs nem a existência, titularidade ou registro do número. Não aceita máscara, espaços ou prefixo omitido.

## F10 — Chave Pix e-mail (`ChavePixEmailValidator`)

Converte para minúsculas de forma independente de localidade, aplica o perfil da [API DICT 2.13.0](https://bcb.gov.br/content/estabilidadefinanceira/pix/API-DICT.html) e limita a 77 caracteres. Esta regra é distinta do perfil geral de F05: por exemplo, `&` e `%` são rejeitados como chave Pix. Caracteres não ASCII são rejeitados antes da conversão.

## F11 — Chave Pix aleatória (`ChavePixAleatoriaValidator`)

Verifica representação canônica UUID de 36 caracteres: grupos hexadecimais de 8, 4, 4, 4 e 12 caracteres separados por hífens. Aceita hexadecimal em maiúsculas e minúsculas; rejeita grupos incompletos, caracteres não hexadecimais e hífens fora de posição. A forma não prova que o identificador foi gerado ou registrado no DICT. Fonte: [manual DICT](https://www.bcb.gov.br/content/estabilidadefinanceira/pix/Regulamento_Pix/versoes_futuras/X_ManualOperacionaldoDICT-versao8-2.pdf).

## F12 — Detecção de chave Pix (`ChavePixValidator`)

Classifica pela forma e chama F07–F11, sem escolher um tipo apenas por ser o primeiro a passar. A precedência é e-mail contendo `@`, telefone iniciado por `+`, CPF de 11 dígitos ou mascarado, CNPJ com 14 posições ou mascarado e UUID com hífens nas posições canônicas. Sequência de 11 dígitos segue CPF, inclusive com DV incorreto; nesse caso preserva o erro e o tipo. Entradas não reconhecíveis recebem `TIPO_PIX_NAO_IDENTIFICADO`. A sobrecarga com tipo explícito exige `TipoChavePix` não nulo.

## F13 — Pix Copia e Cola (`PixCopiaEColaValidator`)

`PixCopiaEColaValidator.validar(valor)` valida localmente códigos estáticos e dinâmicos e lança `ValidacaoException` em falha. Interpreta os campos como identificador de dois dígitos, comprimento de dois dígitos e valor, por exemplo `000201`: ID `00`, comprimento `02` e valor `01`. Rejeita cabeçalhos ou valores truncados e confere os limites de campos aninhados. A implementação conta pontos de código Unicode para comprimentos TLV e usa bytes UTF-8 para CRC; essa interpretação precisa ser conferida contra a especificação EMV/BR Code completa, principalmente para caracteres fora do ASCII.

Na raiz, conferir os campos obrigatórios, seus tamanhos e valores, inclusive indicador `00 = 01`, categoria `52`, moeda `53 = 986`, país `58 = BR`, nome `59`, cidade `60` e CRC `63`. Examinar `62` e o subcampo `05` conforme as regras aplicáveis. Nos templates `26` a `51`, identificar o Pix pelo subcampo `00` igual a `br.gov.bcb.pix`, sem diferenciar caixa. No estático, conferir a chave no subcampo `01`; no dinâmico, conferir a location no subcampo `25`, que não inclui protocolo e tem até 77 caracteres. A localização do template não é fixa em `26`. Conferir obrigatoriedade, duplicidades e campos opcionais conforme a modalidade no [Manual de Padrões para Iniciação do Pix](https://www.bcb.gov.br/content/estabilidadefinanceira/pix/Regulamento_Pix/II_ManualdePadroesparaIniciacaodoPix.pdf), seções 2.5 a 2.7. O manual também define QR composto; seu tratamento exige regras adicionais e não deve ser presumido como coberto pelos dois tipos básicos.

O validador dinâmico deve conferir apenas estrutura local, sem abrir a URL. Isso não confirma autenticidade, situação ou vigência da cobrança. Campos como valor e txid presentes no código dinâmico não substituem os dados da cobrança obtidos pelo PSP.

A versão atual valida a sintaxe da location com domínio e caminho terminando em token não vazio, sem endereço IP, protocolo, porta, consulta ou fragmento. O código dinâmico também não aceita os subcampos de descrição e facilitador da chave estática. QR Pix composto com recorrência é rejeitado por ainda não implementar suas regras. Essas restrições delimitam o suporte atual; não são confirmação de conformidade completa com todas as modalidades e extensões do BR Code. A validação de e-mail segue o perfil da [API DICT 2.13.0 do Banco Central](https://bcb.gov.br/content/estabilidadefinanceira/pix/API-DICT.html); CPF e CNPJ reutilizam os validadores do projeto.

Para chave telefônica estática, a validação delega a `ChavePixTelefoneValidator`. A implementação não consulta tabelas de códigos atribuídos nem comprova que um telefone estrangeiro possa ser registrado como chave Pix.

Para CRC-16/CCITT-FALSE, começar com `0xFFFF`; para cada byte da carga original em UTF-8 até `6304` inclusive, fazer XOR do byte deslocado 8 bits com o acumulador. Repetir oito vezes: se o bit mais significativo anterior era 1, deslocar à esquerda e aplicar XOR com `0x1021`; caso contrário, apenas deslocar. Manter 16 bits. Sem reflexão e sem XOR final; comparar os quatro dígitos hexadecimais resultantes com o valor do campo `63`, que deve ser o último. Testar exemplos oficiais estático e dinâmico, truncamento, alteração de caractere, campo ausente ou duplicado, comprimento incorreto, CRC alterado e Unicode. A conferência do comprimento de TLV e a codificação devem seguir a edição aplicável do manual.

## F14 — Detecção de placa (`PlacaValidator`)

Reutilizar F03 e F04; retornar `ANTIGA` ou `MERCOSUL` quando a forma for reconhecida. Caso nenhuma corresponda, mostrar na mensagem os dois exemplos `ABC-1234` e `ABC1D23`. Testar ambas, minúsculas e entradas inválidas, inclusive separadores deslocados.

`PlacaValidator.placa(valor)` devolve `TipoPlaca.ANTIGA` ou `TipoPlaca.MERCOSUL`; em falha lança `ValidacaoException` com `Valor deve ser informado` ou `Informe uma placa ABC-1234 ou ABC1D23`. A fachada converte a exceção em resultado com código estável.
