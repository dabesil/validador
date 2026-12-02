# Contribuindo

## Preparar o ambiente

Instale um JDK 17 ou superior e execute, na raiz do projeto:

```sh
./gradlew test
./gradlew build
```

No Windows, use `gradlew.bat` no lugar de `./gradlew`. O Gradle Wrapper obtém a versão do Gradle configurada pelo projeto. As dependências JUnit são usadas apenas nos testes.

## Organizar alterações

- Código de produção fica em `src/main/java/io/github/dabesil/validador/`; testes ficam no pacote correspondente em `src/test/java/`.
- A fachada `Validador` retorna `ResultadoValidacao`. Validadores individuais usam `ValidacaoException`; mantenha o código de erro e a mensagem coerentes entre os dois usos.
- Ao adicionar um formato, teste sucesso, falha, limites, entradas nulas/vazias e máscaras. Confirme que as mensagens não reproduzem dados informados.
- Atualize [a documentação de validações](docs/validadores.md) e, se a API ou os formatos mudarem, o README.
- Não adicione acesso à rede aos validadores: Pix Copia e Cola verifica a carga localmente.

Para propostas que mudem a API pública ou o comportamento de validação, descreva exemplos de entrada e resultado e informe os testes executados no pull request. Ao compartilhar exemplos, use dados fictícios ou vetores de teste públicos.
