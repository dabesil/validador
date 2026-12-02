# Plano de desenvolvimento — ValidaBR 1.0

> Registro histórico do planejamento. As decisões, exemplos de código e marcos abaixo podem divergir da implementação atual. Para uso e formatos suportados, consulte o [README](../README.md) e [Validadores](validadores.md).

## Objetivo e limites

Entregar uma biblioteca Java 17+ em um único JAR, sem dependências de execução, para validar **formato e integridade local** de dados brasileiros comuns. Não haverá chamadas de rede nem confirmação de existência, cadastro, entrega ou autorização por terceiros.

Ficam fora do escopo da v1.0: registro e titularidade de chave Pix, vigência de cobrança Pix, situação cadastral de CPF/CNPJ, entrega de e-mail e autorização/emissão de cartão.

## Decisões de arquitetura

- **Pacote-base sugerido:** `br.com.validabr`.
- **API estável e estática:** `ValidaBR`, com uma operação por tipo de entrada. Evita estado, I/O e configuração externa.
- **Resultado imutável:** `ResultadoValidacao` como `record`. Sempre expõe `valido()`, `codigo()` e `mensagem()`; a classificação é opcional em `tipo()`.
- **Enumerações públicas:** `CodigoErro`, `TipoChavePix` e `TipoPlaca`.
- **Normalização privada por validador:** somente remover/aceitar os separadores explicitamente permitidos para aquela feature. Não aplicar normalização genérica ampla, pois ela pode transformar entradas inválidas em válidas.
- **Sem dados da entrada nas respostas:** erros e mensagens são constantes e seguros para logs.

### Contrato público inicial

```java
package br.com.validabr;

public final class ValidaBR {
    public static ResultadoValidacao cpf(String valor);
    public static ResultadoValidacao cnpj(String valor);
    public static ResultadoValidacao placaAntiga(String valor);
    public static ResultadoValidacao placaMercosul(String valor);
    public static ResultadoValidacao placa(String valor);
    public static ResultadoValidacao email(String valor);
    public static ResultadoValidacao cartaoCredito(String valor);
    public static ResultadoValidacao chavePix(String valor, TipoChavePix tipo);
    public static ResultadoValidacao chavePix(String valor);
    public static ResultadoValidacao pixCopiaECola(String valor);
}

public record ResultadoValidacao(
    boolean valido,
    CodigoErro codigo,
    String mensagem,
    String tipo
) {
    public static ResultadoValidacao valido() { /* ... */ }
    public static ResultadoValidacao valido(String tipo) { /* ... */ }
    public static ResultadoValidacao invalido(CodigoErro codigo) { /* ... */ }
}
```

`tipo()` retorna `null` quando não aplicável. Para resultados válidos, recomenda-se `codigo = OK` e `mensagem = "Válido"`; a convenção deve ser documentada e mantida. Para resultados inválidos de detectores, `tipo` pode ser preenchido apenas quando o tipo foi reconhecido com segurança — por exemplo, uma sequência de 11 dígitos identificada como CPF, mas com dígito verificador incorreto.

## Catálogo de erros e mensagens

O código, não a mensagem, é o contrato de integração. Mensagens são curtas, em português, e não interpolam o valor da entrada.

| Código | Mensagem | Uso principal |
| --- | --- | --- |
| `OK` | `Válido` | sucesso |
| `CAMPO_OBRIGATORIO` | `Campo obrigatório` | `null`, vazio ou somente espaços |
| `FORMATO_INVALIDO` | `Formato inválido` | caracteres, máscara ou estrutura inválidos |
| `COMPRIMENTO_INVALIDO` | `Comprimento inválido` | tamanho fora da faixa aceita |
| `DIGITO_VERIFICADOR_INVALIDO` | `Dígito verificador inválido` | CPF, CNPJ e cartão com estrutura reconhecida |
| `SEQUENCIA_REPETIDA` | `Sequência repetida não é permitida` | CPF com todos os algarismos iguais |
| `TIPO_PIX_NAO_IDENTIFICADO` | `Tipo de chave Pix não identificado` | detecção Pix sem formato reconhecido |
| `TELEFONE_PIX_INTERNACIONAL_OBRIGATORIO` | `Informe o telefone no formato internacional` | Pix telefone sem `+` ou código do país |
| `PLACA_NAO_RECONHECIDA` | `Informe uma placa ABC-1234 ou ABC1D23` | detecção de placa sem correspondência |
| `PIX_COPIA_E_COLA_INVALIDO` | `Código Pix Copia e Cola inválido` | TLV, campo obrigatório ou CRC inválido |

Erros internos mais granulares podem existir nas implementações, mas não devem ser públicos na 1.0 sem necessidade. `PIX_COPIA_E_COLA_INVALIDO` simplifica o contrato de BR Code, cujo erro específico não agrega ação ao consumidor da API.

## Organização do código e testes

```text
src/main/java/br/com/validabr/
  ValidaBR.java
  ResultadoValidacao.java
  CodigoErro.java
  TipoChavePix.java
  TipoPlaca.java
  internal/
    CpfValidator.java
    CnpjValidator.java
    PlacaValidator.java
    EmailValidator.java
    CartaoValidator.java
    PixKeyValidator.java
    BrCodeValidator.java
    Mod11.java
    Luhn.java
    Crc16CcittFalse.java
src/test/java/br/com/validabr/
  ...Test.java
src/test/resources/
  brcode-estatico.txt
  brcode-dinamico.txt
```

Usar JUnit 5 somente como dependência de teste. O JAR publicado contém exclusivamente código JDK 17. Criar testes de tabela para cada feature: sucesso, falha, limites e regressões de máscaras. Toda validação pública deve testar `null`, `""` e `"   "` com `CAMPO_OBRIGATORIO`.

## Fase 0 — Fundação

1. Criar o projeto Maven ou Gradle com `--release 17`, encoding UTF-8 e geração de JAR.
2. Implementar `ResultadoValidacao`, os enums e fábricas internas de resultado.
3. Definir mensagens em um único local, como `Mensagens` interno.
4. Escrever testes do contrato transversal: imutabilidade, ausência do valor nas mensagens e entradas obrigatórias.
5. Configurar cobertura e execução limpa em CI (`test` e empacotamento).

**Saída:** a API compila, os contratos de resultado estão testados e novas features não precisam repetir a infraestrutura.

## Fase 1 — Validações básicas

| Ordem | Feature | Implementação e casos essenciais |
| --- | --- | --- |
| 1 | F01 CPF | Aceitar `12345678909` e `123.456.789-09`; permitir apenas estes formatos; rejeitar 10/12 dígitos, pontuação deslocada, letras, repetidos e DV inválido. Aplicar os dois cálculos oficiais de módulo 11. |
| 2 | F02 CNPJ | Aceitar CNPJ numérico e alfanumérico nas formas sem máscara e com `XX.XXX.XXX/XXXX-XX`; validar os dois DVs pelo algoritmo oficial, com vetores de referência da Receita. Preservar letras ASCII maiúsculas/minúsculas conforme a especificação do CNPJ alfanumérico e normalizar para maiúsculas antes do cálculo. |
| 3 | F03 Placa antiga | Regex estrita `(?i)^[A-Z]{3}-?\\d{4}$`; hífen apenas na posição 4; retornar `ANTIGA` quando válido. |
| 4 | F04 Placa Mercosul | Regex estrita `(?i)^[A-Z]{3}\\d[A-Z]\\d{2}$`; retornar `MERCOSUL` quando válido. |
| 5 | F14 Detecção de placa | Chamar os dois validadores. Em falha, retornar `PLACA_NAO_RECONHECIDA` sem vazar erros internos que não se aplicam ao detector. |
| 6 | F05 E-mail | Perfil ASCII pragmático: uma única `@`; parte local não vazia, domínio não vazio; sem espaços nem controles; aceitar `+`. Não alegar conformidade total com RFC 5322. |
| 7 | F06 Cartão | Documentar a faixa como 12–19 dígitos após normalização. Aceitar somente dígitos, espaços simples e hífens como separadores, sem separadores duplicados/nas pontas; aplicar Luhn; distinguir formato, comprimento e DV. |

**Ponto de decisão antes da F02:** confirmar em fonte oficial os vetores alfanuméricos vigentes e a tabela de conversão dos caracteres. Não deduzir essa regra a partir do algoritmo de CNPJ numérico.

## Fase 2 — Chaves Pix

1. Implementar `TipoChavePix { CPF, CNPJ, TELEFONE, EMAIL, ALEATORIA }`.
2. A sobrecarga tipada rejeita tipo `null` com uma exceção de programação clara (`NullPointerException` via `Objects.requireNonNull`); `valor` continua sendo dado de usuário e retorna resultado.
3. Implementar os tipos na sequência abaixo:

| Feature | Regra de implementação | Regressões obrigatórias |
| --- | --- | --- |
| F07 CPF | Delegar a F01 sem trocar seu resultado. | CPF mascarado válido; CPF de 11 dígitos com DV inválido preserva `DIGITO_VERIFICADOR_INVALIDO`. |
| F08 CNPJ | Delegar a F02; aceitar formatos numéricos e alfanuméricos permitidos pelo DICT após a normalização delimitada. | Ambos os formatos válidos e DV inválido. |
| F09 Telefone | Exigir E.164: `+` seguido de 1 a 15 dígitos, primeiro dígito 1–9. | Sem `+`, DDI ausente, caracteres e 15 dígitos. |
| F10 E-mail | Converter para minúsculas antes da validação; máximo de 77 caracteres após normalização; perfil DICT documentado. | 77/78 caracteres, `+`, espaços e domínio/local vazios. |
| F11 Aleatória | Exigir UUID canônico RFC 4122: `8-4-4-4-12` hexadecimal, hífens nas posições fixas. | Maiúsculas/minúsculas, grupo curto, hífen deslocado e caractere não hexadecimal. |
| F12 Detecção | Ordem determinística: UUID → e-mail (presença de `@`) → telefone (início `+`) → CPF (11 dígitos) → CNPJ (14 caracteres elegíveis) → não identificado. | CPF ambíguo/inválido preserva erro de DV; entrada de 11 dígitos sempre segue CPF. |

O detector não deve “tentar até validar”: primeiro classifica pela forma e então delega. Assim, uma entrada reconhecível inválida não vira o erro genérico de tipo desconhecido.

## Fase 3 — Pix Copia e Cola

1. Tratar a carga como TLV EMV: `ID` (2 numéricos), `length` (2 numéricos) e valor com comprimento exato. Fazer parse sequencial sem recursão implícita e rejeitar sobra, truncamento e comprimento impossível.
2. Validar campos raiz obrigatórios e a presença/estrutura de `26` ou `36` para Merchant Account Information, conforme BR Code estático/dinâmico.
3. Distinguir estático de dinâmico pelos campos do BR Code; para dinâmico, validar apenas estrutura local — nunca abrir ou consultar a URL.
4. Exigir campo `63` com comprimento `04`, sempre como último campo, e calcular CRC-16/CCITT-FALSE sobre a carga até `6304` (sem o valor CRC). Comparar em hexadecimal, de forma case-insensitive.
5. Adicionar aos recursos de teste exemplos oficiais estático e dinâmico, além de mutações: um byte alterado, CRC alterado, tag obrigatória ausente, tamanho truncado e campo após CRC.

**Saída:** F13 rejeita códigos alterados ou cortados e aceita vetores oficiais sem acesso à rede.

## Critérios de pronto por feature

Uma feature só é concluída quando:

- está acessível pela API pública;
- tem testes de êxito, falha e limites relevantes;
- cobre `null`, vazio e espaços com `CAMPO_OBRIGATORIO`;
- documenta os formatos/máscaras aceitos e os códigos de erro possíveis;
- não inclui entrada do usuário em mensagens ou exceções de validação;
- não adiciona dependência em produção nem I/O externo.

## Documentação e publicação da 1.0

O README deve conter uma tabela de métodos, entradas aceitas, exemplos de uso, matriz de erros e esta ressalva em destaque:

> ValidaBR confirma formato e integridade local. Não confirma cadastro, titularidade, entrega, autorização, vigência ou qualquer estado mantido por serviços externos.

Antes da tag `v1.0.0`: executar suíte completa em JDK 17, testar o JAR em um projeto consumidor mínimo, revisar compatibilidade binária da API pública, gerar Javadoc e publicar checksum do artefato.

## Marcos sugeridos

| Marco | Conteúdo | Evidência de aceite |
| --- | --- | --- |
| M1 — Base e documentos | Fase 0 | API e contrato de erro testados |
| M2 — Básicos | F01–F06 e F14 | testes de formatos, DVs, Luhn e detecção de placa |
| M3 — Pix Keys | F07–F12 | matriz de tipos, ambiguidades e preservação de erros |
| M4 — BR Code | F13 | vetores estático/dinâmico e mutações inválidas |
| M5 — Release | README, Javadoc e JAR | consumidor externo compila e executa |
