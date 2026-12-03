# API de Tarefas

API REST em Java e Spring Boot para cadastrar usuários e gerenciar tarefas. Comecei o projeto com uma lista em memória e evoluí para PostgreSQL. Usei o projeto para praticar persistência, validação, testes automatizados e análise das consultas geradas pelo Hibernate.

**Tecnologias:** Java 21, Spring Boot 4, Spring Web MVC, Spring Data JPA, Hibernate, PostgreSQL, Flyway, Maven, JUnit 5 e Mockito.

## O que a API faz

- Cadastra usuários e vincula cada nova tarefa a um usuário existente.
- Permite consultar, listar, filtrar, paginar, concluir e excluir tarefas.
- Valida a entrada com DTOs e centraliza os erros HTTP em um `@RestControllerAdvice`.
- Usa migrações SQL versionadas com Flyway para manter a estrutura do banco.

## Como rodar localmente

Você precisa de **JDK 21** e **PostgreSQL**. Crie um banco vazio chamado `tarefas_db` no PostgreSQL local (porta `5432`). O Flyway cria as tabelas na primeira execução. Use um usuário do banco com permissão para aplicar as migrações.

Clone o repositório e, no Windows, rode no PowerShell:

```powershell
git clone https://github.com/jaaodev/tarefas-api-springboot.git
cd tarefas-api-springboot/tarefas-api
$env:DB_USER = "seu_usuario"
$env:DB_PASSWORD = "sua_senha"
$env:SPRING_PROFILES_ACTIVE = "dev"
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS, defina as mesmas variáveis com `export` e rode `./mvnw spring-boot:run`. O perfil `dev` usa `http://localhost:8081` por padrão. Se usar o [arquivo de requisições](requisicoes.http), ajuste a porta dos exemplos para a da sua aplicação.

## Exemplo: do cadastro à conclusão

**1. Cadastre um usuário:**

```http
POST http://localhost:8081/usuarios
Content-Type: application/json

{
  "nome": "Usuário de demonstração",
  "email": "demo@example.com"
}
```

A resposta é `201 Created` com uma mensagem em texto. Pegue o ID do usuário no PostgreSQL, por exemplo com `SELECT id FROM usuarios WHERE email = 'demo@example.com' ORDER BY id DESC LIMIT 1;`.

**2. Cadastre uma tarefa:** troque o `1` pelo ID obtido no passo anterior.

```http
POST http://localhost:8081/tarefas
Content-Type: application/json

{
  "descricao": "Estudar Spring Boot",
  "concluida": false,
  "usuarioId": 1
}
```

A resposta é `201 Created` com uma mensagem em texto. O ID da tarefa é gerado no banco e não vem no corpo da resposta.

**3. Consulte e conclua a tarefa:**

| Método | Rota | O que esperar |
| --- | --- | --- |
| GET | `/tarefas/lista/dto` | Lista em JSON. Localize a tarefa recém-criada e copie o ID. |
| GET | `/tarefas/dto/{id}` | Retorna o ID, a descrição, o estado de conclusão e os dados básicos do usuário. |
| PATCH | `/tarefas/{id}/concluir` | Retorna `200 OK` e marca a tarefa como concluída. Repita o GET para ver `concluida: true`. |
| DELETE | `/tarefas/{id}` | Exclui a tarefa e retorna `200 OK`. |

Descrição em branco ou ID de usuário ausente ou inválido retornam `400 Bad Request`. Um usuário ou uma tarefa que não existe retorna `404 Not Found`. Tentar concluir uma tarefa já concluída retorna `409 Conflict`.

## Testes e consultas

- **Service:** testes com JUnit e Mockito cobrem cadastro e conclusão. No cadastro, uso `ArgumentCaptor` para conferir os dados enviados ao repositório.
- **Persistência:** testes de integração com PostgreSQL verificam o relacionamento entre tarefas e usuários e comparam o carregamento sob demanda (`LAZY`) com `JOIN FETCH` e `@EntityGraph`. A comparação ajuda a observar o problema de N+1 pela quantidade de consultas SQL.

Para rodar a suíte, crie um banco vazio e separado chamado `tarefa_test_db`, mantenha as credenciais definidas e execute na pasta `tarefas-api`:

```powershell
.\mvnw.cmd "-Dspring.profiles.active=test" test
```

No Linux ou macOS: `./mvnw -Dspring.profiles.active=test test`.

Desenvolvido por [João Rocha (@jaaodev)](https://github.com/jaaodev).
