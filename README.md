# Baozi Store – API REST

Atividade Prática da disciplina **Desenvolvimento Web Back End** – Centro Universitário Internacional UNINTER
Curso: Análise e Desenvolvimento de Sistemas
Aluno: **Gabriel Torres Georgeto – RU 5457779**

API REST para a Baozi Store, uma pequena loja de pão chinês. A API controla **clientes**, **produtos** e **pedidos**. Ela foi feita com Java, Spring Boot e Spring Data JPA, seguindo a arquitetura MVC do Spring.

## Tecnologias

- Java 17 ou superior
- Spring Boot 3.5 (Spring Web + Spring Data JPA/Hibernate)
- Banco H2 (padrão, gravado em arquivo) ou MySQL (opcional)
- Maven
- Postman (testes)

## Estrutura do projeto

```
BaoziStore/
├── pom.xml
├── src/main/java/br/com/baozistore/
│   ├── BaoziStoreApplication.java
│   ├── model/        Cliente, Produto, Pedido (entidades JPA)
│   ├── repository/   ClienteRepository, ProdutoRepository, PedidoRepository
│   └── controller/   ClienteController, ProdutoController, PedidoController
├── src/main/resources/
│   ├── application.properties         (H2 - padrão)
│   └── application-mysql.properties   (MySQL - opcional)
├── src/test/java/...                  teste automatizado do fluxo completo
├── postman/BaoziStore.postman_collection.json
├── diagramas/diagrama_caso_de_uso.png (e .svg)
└── documentacao/
    ├── trabalho_final.pdf
    └── trabalho_editavel.docx
```

## Instalação

1. Instale o **JDK 17** (ou mais recente) e confira com `java -version`.
2. Instale o **Maven** e confira com `mvn -version`. O IntelliJ IDEA, o Eclipse e o VS Code (com o Extension Pack for Java) já trazem o Maven embutido, então dá para abrir o projeto direto pela IDE.
3. Baixe ou clone este repositório.

## Como executar

Na pasta do projeto:

```bash
mvn spring-boot:run
```

A API sobe em **http://localhost:8080**. A mensagem `Started BaoziStoreApplication` no console indica que a aplicação está pronta.

Pela IDE: abra o projeto como projeto Maven e execute a classe `BaoziStoreApplication`.

Para rodar o teste automatizado (cadastro, consulta, atualização, validações e exclusão):

```bash
mvn test
```

## Configuração do banco

### H2 (padrão, não precisa instalar nada)

- URL: `jdbc:h2:file:./data/baozistore`. Os dados ficam na pasta `data/` e continuam salvos depois que a aplicação é reiniciada.
- As tabelas `cliente`, `produto` e `pedido` são criadas automaticamente (`spring.jpa.hibernate.ddl-auto=update`).
- Console web: http://localhost:8080/h2-console
  JDBC URL `jdbc:h2:file:./data/baozistore`, usuário `sa`, senha em branco.
- Para começar do zero, pare a aplicação e apague a pasta `data/`.

### MySQL (opcional)

1. Ajuste o usuário e a senha em `src/main/resources/application-mysql.properties` (o padrão é `root`/`root`).
2. Execute com o perfil mysql:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

O banco `baozistore` é criado automaticamente na primeira execução.

## Endpoints

URL base: `http://localhost:8080`

| Método | URL | Descrição | Sucesso |
|---|---|---|---|
| POST | /clientes | Cadastra cliente | 201 |
| GET | /clientes | Lista clientes | 200 |
| GET | /clientes/{id} | Consulta cliente por id | 200 |
| PUT | /clientes/{id} | Atualiza cliente | 200 |
| DELETE | /clientes/{id} | Exclui cliente | 200 |
| POST | /produtos | Cadastra produto | 201 |
| GET | /produtos | Lista produtos | 200 |
| GET | /produtos/{id} | Consulta produto por id | 200 |
| PUT | /produtos/{id} | Atualiza produto | 200 |
| DELETE | /produtos/{id} | Exclui produto | 200 |
| POST | /pedidos | Registra pedido | 201 |
| GET | /pedidos | Lista pedidos | 200 |
| GET | /pedidos/{id} | Consulta pedido por id | 200 |
| PUT | /pedidos/{id} | Atualiza pedido | 200 |
| DELETE | /pedidos/{id} | Exclui pedido | 200 |

### Exemplos de corpo (JSON)

```json
POST /clientes
{ "nome": "Gabriel Torres Georgeto5457779", "clienteDesde": "2026-11-28" }

POST /produtos
{ "nome": "Baozi Tradicional", "preco": 12.00, "estoque": true }

POST /pedidos
{ "clienteId": 1, "produtoId": 1, "quantidade": 3 }
```

### Validações e códigos de erro

- **400 Bad Request**: nome vazio, preço menor ou igual a zero, estoque não informado, pedido com cliente ou produto inexistente, produto sem estoque ou quantidade menor ou igual a zero. A resposta traz a mensagem no campo `"erro"`.
- **404 Not Found**: id inexistente em GET, PUT ou DELETE.
- **409 Conflict**: tentativa de excluir um cliente ou produto que tem pedidos. Nesse caso, exclua o pedido primeiro.

## Testes no Postman

1. No Postman: **Import** → selecione `postman/BaoziStore.postman_collection.json`.
2. Com a API rodando, execute as pastas na ordem de 1 a 6, ou use **Run collection**.
3. Os POSTs gravam automaticamente `clienteId`, `produtoId` e `pedidoId` nas variáveis da coleção. A variável `baseUrl` vale `http://localhost:8080`.
4. A pasta 5 mostra as validações: pedidos inválidos devem ser recusados com status 400.
5. Na exclusão, a ordem é pedido → cliente → produto.

Dica: rode a coleção com o banco vazio (apague a pasta `data/`) para que os ids sejam 1, iguais aos do documento.

## Diagrama de Caso de Uso

`diagramas/diagrama_caso_de_uso.png`. Ator: Usuário da API. Casos de uso: cadastrar, listar, consultar por ID, atualizar e excluir clientes, produtos e pedidos.
