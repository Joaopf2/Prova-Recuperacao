# Contexto do Projeto: Sistema de Cadastro de Filmes

## 1. Visão Geral
Aplicação web simples em Java dividida em duas camadas principais desacopladas, seguindo o padrão arquitetural **MVC**:
* **Backend:** API REST desenvolvida com **Spring Boot**, responsável pelas regras de negócio e persistência no banco de dados **MySQL**.
* **Frontend:** Aplicação web desenvolvida com **JSF (Jakarta/JavaServer Faces)** que atua como cliente HTTP, consumindo a API REST do backend para realizar o cadastro e listagem de filmes.

---

## 2. Stack Tecnológica
* **Linguagem:** Java 17+
* **Backend:** Spring Boot 3.x (Spring Web, Spring Data JPA, Lombok, Validation)
* **Banco de Dados:** MySQL 8.x
* **Frontend:** JSF (PrimeFaces opcional para facilitar componentes, ou JSF puro com HTML5/CSS), `RestTemplate` ou `WebClient` / `HttpClient` nativo do Java para consumo da API.
* **Gerenciador de Dependências:** Maven

---

## 3. Modelagem de Domínio (Baseada no Diagrama UML)

### 3.1. Enum `Midia`
Representa o tipo de mídia física do filme. No banco de dados, será persistido preferencialmente como `STRING` (`@Enumerated(EnumType.STRING)`) ou `ORDINAL` conforme necessidade, mas garantindo a integridade via Enum.

> *Nota sobre o diagrama:* O campo `attribute5` presente no diagrama foi substituído por `DVD` para manter a coerência de domínio com `CD` e `FITA_MAGNETICA`.

```java
public enum Midia {
    CD,
    DVD,
    FITA_MAGNETICA
}
```

### 3.2. Entidade `Filme`
> *Nota sobre o diagrama:* O atributo `duaracao` foi corrigido para `duracao` seguindo a ortografia padrão.

| Atributo | Tipo Java | Tipo MySQL | Restrições / Anotações |
| :--- | :--- | :--- | :--- |
| `id` | `Long` | `BIGINT` | `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)` |
| `nome` | `String` | `VARCHAR(150)` | `@NotBlank`, `nullable = false` |
| `produtor` | `String` | `VARCHAR(150)` | `@NotBlank`, `nullable = false` |
| `duracao` | `Float` | `FLOAT` | `@NotNull`, `@Positive` (em minutos ou horas) |
| `midia` | `Midia` (Enum) | `VARCHAR(30)` | `@Enumerated(EnumType.STRING)`, `@NotNull` |

---

## 4. Arquitetura e Estrutura de Pastas

### 4.1. Projeto Backend (`filmes-api`)
```text
src/main/java/com/exemplo/filmesapi/
├── controller/
│   └── FilmeController.java      # Endpoints REST (@RestController)
├── model/
│   ├── Filme.java                # Entidade JPA (@Entity)
│   └── Midia.java                # Enum
├── repository/
│   └── FilmeRepository.java      # Interface JpaRepository<Filme, Long>
└── service/
    └── FilmeService.java         # Regras de negócio
```

### 4.2. Projeto Frontend (`filmes-web`)
```text
src/main/
├── java/com/exemplo/filmesweb/
│   ├── bean/
│   │   └── FilmeBean.java        # ManagedBean (@Named, @ViewScoped)
│   ├── dto/
│   │   ├── FilmeDTO.java         # Objeto de transferência para o formulário
│   │   └── Midia.java            # Enum espelhado para popular o SelectOneMenu
│   └── service/
│       └── FilmeApiClient.java   # Serviço HTTP que consome o Backend Spring Boot
└── webapp/
    └── index.xhtml               # Tela principal com o formulário JSF
```

---

## 5. Especificação da API REST (Backend)

* **Base URL:** `http://localhost:8080/api/filmes`

| Método HTTP | Endpoint | Descrição | Payload (Request Body) | Resposta (Success) |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/filmes` | Cadastra um novo filme | JSON `Filme` | `201 Created` (JSON `Filme` salvo) |
| `GET` | `/api/filmes` | Lista todos os filmes | - | `200 OK` (Lista JSON de `Filme`) |
| `GET` | `/api/filmes/midias` | Retorna os valores do Enum `Midia` | - | `200 OK` (`["CD", "DVD", "FITA_MAGNETICA"]`) |

### Exemplo de Payload JSON (`POST /api/filmes`):
```json
{
  "nome": "De Volta para o Futuro",
  "produtor": "Bob Gale",
  "duracao": 116.0,
  "midia": "FITA_MAGNETICA"
}
```

---

## 6. Configuração do Banco de Dados (MySQL)

### 6.1. Script Inicial SQL
```sql
CREATE DATABASE IF NOT EXISTS db_filmes CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_filmes;
```

### 6.2. `application.properties` (Backend)
```properties
server.port=8080

# Configuração MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/db_filmes?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=sua_senha_aqui
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

---

## 7. Especificação da Interface (Frontend JSF)

A página `index.xhtml` deve conter um formulário simples e direto (`<h:form>`) com os seguintes componentes:

1. **Campo Nome do Filme:** `<h:inputText value="#{filmeBean.filme.nome}" required="true" />`
2. **Campo Produtor:** `<h:inputText value="#{filmeBean.filme.produtor}" required="true" />`
3. **Campo Duração:** `<h:inputText value="#{filmeBean.filme.duracao}" required="true" />`
4. **Campo Tipo de Mídia (Dropdown):**
   ```xml
   <h:selectOneMenu value="#{filmeBean.filme.midia}" required="true">
       <f:selectItem itemLabel="Selecione a mídia..." itemValue="" noSelectionOption="true" />
       <f:selectItems value="#{filmeBean.tiposMidia}" />
   </h:selectOneMenu>
   ```
5. **Botão Salvar:** `<h:commandButton value="Cadastrar Filme" action="#{filmeBean.salvar}" />`
6. **Feedback ao Usuário:** `<h:messages globalOnly="true" />` para exibir confirmação de cadastro ou erros de comunicação com a API.
7. *(Opcional)* **Tabela de Listagem:** `<h:dataTable>` logo abaixo do formulário exibindo os filmes já cadastrados via `GET /api/filmes`.

---

## 8. Fluxo de Execução (Passo a Passo)
1. O usuário acessa a aplicação JSF (ex: `http://localhost:8081/filmes-web/index.xhtml`).
2. O `FilmeBean` carrega as opções do Enum `Midia` para preencher o `<h:selectOneMenu>`.
3. O usuário preenche **Nome**, **Produtor**, **Duração**, escolhe a **Mídia** e clica em **Cadastrar Filme**.
4. O `FilmeBean` aciona o `FilmeApiClient`, que serializa o `FilmeDTO` em JSON e envia uma requisição `POST` para `http://localhost:8080/api/filmes`.
5. O `FilmeController` no Spring Boot recebe o JSON, converte automaticamente o campo `midia` para o Enum `Midia`, valida os dados e chama o `FilmeService`.
6. O `FilmeRepository` executa o `INSERT` na tabela `filme` do MySQL.
7. O Backend retorna HTTP `201 Created` e o Frontend exibe a mensagem *"Filme cadastrado com sucesso!"* e limpa o formulário.