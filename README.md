# 💱 Conversor de Moedas em Java (Versão Avançada)

Um aplicativo de **console** robusto e rico em recursos em **Java** para converter valores entre diferentes moedas.
Utiliza a **ExchangeRate-API** para obter taxas de câmbio em tempo real e inclui funcionalidades como histórico de conversões e registro automático em arquivo.

---

## 🚀 Funcionalidades

* **Conversão entre múltiplas moedas**
  Suporte para 9 pares de moedas populares:
  **USD, BRL, ARS, COP, EUR e JPY**.

* **Histórico de conversões em sessão**
  Visualize todas as conversões realizadas durante a execução atual.

* **Registro de logs em arquivo**
  Cada conversão é registrada em `historico_de_conversoes.log` com data, hora, moedas, valores e taxa utilizada.

* **Interface interativa via console**
  Menu dinâmico e intuitivo, com tratamento de erros para entradas inválidas e problemas de conexão.

---

## 📋 Pré-requisitos

* **JDK**: versão **17** ou superior
* **IDE**: recomendado **IntelliJ IDEA**
* **Maven**: para gerenciamento de dependências
* **Conta na ExchangeRate-API**: necessário obter uma chave gratuita

---

## ⚙️ Instalação e Configuração

### 1. Obter uma chave de API

* Crie uma conta gratuita em: [https://www.exchangerate-api.com/](https://www.exchangerate-api.com/)
* Copie sua **API Key**

### 2. Clonar e abrir o projeto

```bash
git clone https://github.com/seuusuario/conversor-de-moedas.git
cd conversor-de-moedas
```

---

## 📦 Dependência Maven

Confirme que o arquivo `pom.xml` contém a dependência abaixo:

```xml
<dependencies>
  <dependency>
    <groupId>com.google.code.gson</groupId>
    <artifactId>gson</artifactId>
    <version>2.10.1</version>
  </dependency>
</dependencies>
```

---

## 🔑 Configurar a Chave da API

No arquivo:

```
src/main/java/ConversorDeMoedas.java
```

Defina a chave da API:

```java
private static final String API_KEY = "SUA_API_KEY_AQUI";
```

Substitua pelo valor da sua chave.

> 🔒 **Dica de segurança**: utilize variáveis de ambiente em vez de deixar a chave fixa no código-fonte.

---

## ▶️ Como Executar

### Via IntelliJ IDEA

1. Abra o arquivo `ConversorDeMoedas.java`
2. Execute o método `main`

### Via Maven (CLI)

```bash
mvn clean package
mvn exec:java -Dexec.mainClass=ConversorDeMoedas
```

---

## 🖥️ Exemplo de Uso

```text
****************************************************
*     Bem-vindo ao Conversor de Moedas em Java      *
****************************************************

--- Menu de Conversão ---
1. Dólar Americano (USD) -> Real Brasileiro (BRL)
2. Real Brasileiro (BRL) -> Dólar Americano (USD)
3. Dólar Americano (USD) -> Peso Argentino (ARS)
4. Peso Argentino (ARS) -> Dólar Americano (USD)
5. Real Brasileiro (BRL) -> Peso Colombiano (COP)
6. Peso Colombiano (COP) -> Real Brasileiro (BRL)
7. Euro (EUR) -> Real Brasileiro (BRL)
8. Real Brasileiro (BRL) -> Euro (EUR)
9. Dólar Americano (USD) -> Iene Japonês (JPY)
10. Ver Histórico de Conversões
11. Sair
-------------------------
Escolha uma opção: 1
Digite o valor que deseja converter: 100
Valor 100.00 [USD] equivale a 490.50 [BRL]
```

### Histórico

```text
--- Histórico de Conversões ---
[2023-10-27 15:30:05] 100.00 USD -> 490.50 BRL
-----------------------------
```

---

## 🛠️ Arquitetura do Código

* **ConversorDeMoedas**
  Ponto de entrada da aplicação. Controla o menu e o fluxo principal.

* **ExchangeRateClient**
  Responsável pelas requisições HTTP e pelo parsing do JSON retornado pela API.

* **ConversionService**
  Contém a lógica de conversão e formatação dos valores.

* **ConversionHistory**
  Gerencia o histórico de conversões em memória.

* **ConversionLogger**
  Responsável pelo registro das conversões em arquivo utilizando `java.nio.file`.

---

## 📖 Tecnologias Utilizadas

* **Java 17+**
* **HttpClient** — requisições HTTP
* **Gson** — parsing de JSON
* **java.time** — manipulação de datas e horas
* **java.nio.file** — escrita de arquivos
* **ExchangeRate-API** — taxas de câmbio em tempo real

---

## 👨‍💻 Autor

* **Nome**: Ricardo
* **Objetivo**: Criar um projeto robusto e didático em Java, aplicando boas práticas e integração com APIs externas.



