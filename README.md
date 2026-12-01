# Sistema de Cadastro de Filmes (CRUD - Spring Boot + JSF)

Aplicação web em camadas desacopladas (padrão MVC) para o gerenciamento de filmes (`Create`, `Read`, `Update`, `Delete`), seguindo a especificação do projeto.

## Estrutura do Projeto

- `sql/init.sql` — Script SQL inicial para criação do banco `db_filmes` no MySQL.
- `filmes-api/` — **Backend REST API** em Java 17 + Spring Boot 3, Spring Data JPA, Bean Validation e MySQL 8.
- `filmes-web/` — **Frontend Web** em JSF (Jakarta Faces 4.0) consumindo os endpoints HTTP da API.

---

## 1. Configuração do Banco de Dados (MySQL)

1. Certifique-se de que o serviço **MySQL 8** está em execução (`localhost:3306`).
2. Opcionalmente, execute o script `sql/init.sql` (a flag `createDatabaseIfNotExist=true` e `ddl-auto=update` também criam o banco e a tabela `filme` automaticamente).
3. Ajuste o usuário e a senha do seu MySQL em `filmes-api/src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=sua_senha_aqui
   ```

---

## 2. Executando o Backend (`filmes-api` - Porta `8080`)

Você pode executar pelo script pronto na raiz (que já configura o `JAVA_HOME` para o JDK 17 e utiliza o Maven instalado):

```powershell
.\iniciar-api.bat
```

Ou pela IDE (NetBeans, Eclipse, IntelliJ) executando a classe `com.exemplo.filmesapi.FilmesApiApplication`, ou via Maven (`mvn spring-boot:run` dentro de `filmes-api`).

### Documentação Interativa (Swagger UI / OpenAPI 3)
Com o backend em execução, acesse:
- **Swagger UI:** `http://localhost:8080/swagger-ui.html` *(ou `http://localhost:8080/swagger-ui/index.html`)*
- **Especificação JSON (OpenAPI):** `http://localhost:8080/v3/api-docs`

### Endpoints REST Disponíveis (`http://localhost:8080/api/filmes`)

| Método | Rota | Descrição | Retorno |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/filmes` | Cadastra um novo filme | `201 Created` |
| `GET` | `/api/filmes` | Lista todos os filmes | `200 OK` |
| `GET` | `/api/filmes/midias` | Lista os valores do Enum `Midia` (`CD`, `DVD`, `FITA_MAGNETICA`) | `200 OK` |
| `GET` | `/api/filmes/{id}` | Busca um filme específico por ID | `200 OK` / `404` |
| `PUT` | `/api/filmes/{id}` | Atualiza os dados de um filme existente | `200 OK` / `404` |
| `DELETE` | `/api/filmes/{id}` | Remove um filme por ID | `204 No Content` / `404` |

---

## 3. Executando o Frontend (`filmes-web` - Porta `8081` ou GlassFish)

### Opção A: Direto pelo script ou Maven (Jetty EE10 embutido na porta `8081`)
Execute na raiz do projeto:
```powershell
.\iniciar-web.bat
```
*(ou `mvn -Pstandalone jetty:run` dentro da pasta `filmes-web`)*

Acesse no navegador:
- `http://localhost:8081/filmes-web/index.xhtml`

### Opção B: Deploy do WAR no GlassFish 7 / Payara / WildFly
1. Gere o arquivo `.war` limpo (Jakarta EE 10):
   ```powershell
   cd filmes-web
   mvn clean package
   ```
2. Faça o deploy de `filmes-web/target/filmes-web.war` no seu servidor Jakarta EE (atenção para não usar a mesma porta `8080` do backend Spring Boot, ou altere `server.port` no `application.properties`).
