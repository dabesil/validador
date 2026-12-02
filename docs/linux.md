# Gerar e usar o JAR no Linux

O **validador é uma biblioteca Java**, não um aplicativo de linha de comando. O JAR é adicionado ao classpath de outro programa; executá-lo sozinho com `java -jar` não inicia uma aplicação.

## 1. Instalar o JDK

Para compilar o projeto e os exemplos, instale um **JDK**. Para executar um programa que já foi compilado, basta um ambiente de execução Java compatível, versão 17 ou superior.

Os comandos abaixo usam os repositórios oficiais das distribuições indicadas. Os nomes dos pacotes podem variar conforme a versão e a arquitetura. Escolha somente o bloco correspondente ao seu sistema.

### Ubuntu 24.04 e derivados

```sh
sudo apt update
sudo apt install openjdk-17-jdk git
```

### Debian 12 (Bookworm)

```sh
sudo apt update
sudo apt install openjdk-17-jdk git
```

### Debian 13 (Trixie)

```sh
sudo apt update
sudo apt install openjdk-21-jdk git
```

### Fedora

```sh
sudo dnf install java-17-openjdk-devel git
```

### Arch Linux e derivados

```sh
sudo pacman -S jdk17-openjdk git
```

Em outras distribuições, instale um JDK 17 ou 21 e o Git pelo gerenciador de pacotes apropriado. Confirme quais versões estão ativas:

```sh
java -version
javac -version
```

Se houver mais de um JDK instalado, selecione o JDK 17 ou 21 conforme as ferramentas da distribuição, ou defina `JAVA_HOME` para a instalação escolhida antes de executar o Wrapper. O projeto compila para Java 17. O Wrapper atual usa Gradle 8.14.3: para **executar o Gradle**, use JDK 17 a 24; Java 25 requer Gradle 9.1 ou posterior. Consulte a [matriz de compatibilidade do Gradle](https://docs.gradle.org/current/userguide/compatibility.html#java).

## 2. Gerar o JAR

Na raiz do repositório clonado:

```sh
./gradlew build
```

O arquivo gerado é `build/libs/validador-0.1.0-SNAPSHOT.jar`. A primeira execução precisa de internet para baixar o Gradle e as dependências de teste. Não é necessário instalar Gradle globalmente. Se o shell informar permissão negada para `gradlew`, execute `chmod +x gradlew` e tente novamente.

Se o arquivo já estiver disponível, não é necessário executar o build para utilizá-lo. As instruções abaixo assumem que ele está no caminho citado; ajuste o caminho caso o JAR tenha sido copiado para outro diretório ou a versão tenha mudado.

## 3. Usar em um programa Java sem ferramenta de build

Na raiz do repositório, crie um arquivo chamado `Exemplo.java`:

```java
import io.github.dabesil.validador.Validador;

public class Exemplo {
    public static void main(String[] args) {
        var resultado = Validador.cpf("529.982.247-25");
        System.out.println("Válido: " + resultado.valido());
    }
}
```

Compile e execute, ainda na raiz do repositório:

```sh
javac --release 17 -cp build/libs/validador-0.1.0-SNAPSHOT.jar Exemplo.java
java -cp ".:build/libs/validador-0.1.0-SNAPSHOT.jar" Exemplo
```

O `.` no classpath é o diretório com `Exemplo.class`; os dois pontos separam os caminhos no Linux. Saída esperada: `Válido: true`.

## 4. Usar em outro projeto Gradle

Copie o JAR para a pasta `libs/` do projeto consumidor e adicione ao `build.gradle` desse projeto:

```groovy
dependencies {
    implementation files('libs/validador-0.1.0-SNAPSHOT.jar')
}
```

A biblioteca não tem dependências de produção. O [README](../README.md) apresenta os métodos disponíveis e [Validadores](validadores.md) detalha os formatos, códigos de erro e limites do Pix Copia e Cola.

Referências dos pacotes: [Ubuntu 24.04](https://packages.ubuntu.com/noble/openjdk-17-jdk), [Debian 12](https://packages.debian.org/bookworm/openjdk-17-jdk), [Debian 13](https://packages.debian.org/trixie/openjdk-21-jdk), [Fedora](https://packages.fedoraproject.org/pkgs/java-17-openjdk/) e [Arch Linux](https://archlinux.org/packages/extra/x86_64/jdk17-openjdk/).
