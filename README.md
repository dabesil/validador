# validador

Biblioteca Java para validação local de dados brasileiros: CPF, CNPJ numérico e alfanumérico, placas, e-mail, cartão de crédito, chaves Pix e Pix Copia e Cola.

Requer **Java 17 ou superior**, gera um único JAR e não possui dependências de produção. O projeto está em desenvolvimento; a versão configurada é `0.1.0-SNAPSHOT`.

> O validador verifica formato e integridade local. Ele não confirma registro ou titularidade de chave Pix, situação cadastral, entrega de e-mail, autorização de cartão ou vigência de cobrança. O Pix dinâmico não é consultado pela rede.

## Primeiros passos

Clone o repositório e, na raiz, gere o JAR com o Gradle Wrapper:

```sh
git clone https://github.com/dabesil/validador.git
cd validador
./gradlew build
```

No Windows, execute `gradlew.bat build`. O resultado estará em `build/libs/validador-0.1.0-SNAPSHOT.jar`. Na primeira execução, o Wrapper precisa de acesso à internet para baixar o Gradle e as dependências de teste.

Para instalar o JDK e usar o JAR no Ubuntu, Debian e outras distribuições Linux, consulte o [guia para Linux](docs/linux.md).

Para experimentar em outro projeto Gradle, copie o JAR para `libs/` e adicione em `build.gradle`:

```groovy
dependencies {
    implementation files('libs/validador-0.1.0-SNAPSHOT.jar')
}
```
    
## Exemplo

```java
import io.github.dabesil.validador.CodigoErro;
import io.github.dabesil.validador.Validador;
import io.github.dabesil.validador.pix.TipoChavePix;

var cpf = Validador.cpf("529.982.247-25");
if (!cpf.valido()) {
    System.out.println(cpf.codigo() + ": " + cpf.mensagem());
}

var pix = Validador.chavePix("nome+pix@exemplo.com");
System.out.println(pix.tipo());  // EMAIL

var telefone = Validador.chavePix("+5561912345678", TipoChavePix.TELEFONE);
if (telefone.codigo() == CodigoErro.OK) {
    System.out.println("Formato válido");
}
```

Cada método da fachada devolve `ResultadoValidacao`, com `valido()`, `codigo()`, `mensagem()`, `tipo()` e `chave()`. O código de sucesso é `OK`; resultados inválidos têm código estável e mensagem curta. Valores `null`, vazios ou compostos só por espaços retornam `CAMPO_OBRIGATORIO`.

`tipo()` identifica placas detectadas e chaves Pix quando reconhecíveis; na validação Pix com tipo explícito, informa o tipo solicitado. **`chave()` preserva o valor original de entradas Pix**, inclusive em caso de erro; nos demais resultados é `null`. As mensagens não incluem a entrada. Evite registrar resultados Pix completos em logs sem tratar os dados sensíveis.

## Validações disponíveis

| Método | Formato e verificação |
| --- | --- |
| `cpf(valor)` | 11 dígitos ou `XXX.XXX.XXX-XX`; verifica DVs e sequências repetidas |
| `cnpj(valor)` | 12 caracteres numéricos ou alfanuméricos e dois DVs numéricos; com ou sem máscara |
| `placaAntiga(valor)` | `ABC1234` ou `ABC-1234`, sem distinção de caixa |
| `placaMercosul(valor)` | `ABC1D23`, sem distinção de caixa |
| `placa(valor)` | detecta os dois formatos e informa `ANTIGA` ou `MERCOSUL` em `tipo()` |
| `email(valor)` | perfil ASCII usual, incluindo `+` |
| `cartaoCredito(valor)` | 12 a 19 dígitos; espaços simples ou hífens entre grupos; Luhn |
| `chavePix(valor, tipo)` | CPF, CNPJ, telefone, e-mail ou chave aleatória conforme `TipoChavePix` |
| `chavePix(valor)` | detecta o tipo e preserva erros específicos; 11 dígitos são tratados como CPF |
| `pixCopiaECola(valor)` | campos, comprimentos e CRC de BR Code estático ou dinâmico comum |

Os validadores individuais também estão disponíveis; diferentemente da fachada, eles lançam `ValidacaoException` em caso de falha. A lista de códigos, os formatos exatos e os cálculos estão em [Validadores](docs/validadores.md).

## Desenvolvimento

```sh
./gradlew test   # testes
./gradlew build  # testes e JAR
```
