# GraosAPI — projeto de estudo

API REST de exemplo para cadastro de produtores de café, lotes e movimentações de estoque. O projeto integra conceitos de Java 21, Spring Boot, HTTP/REST, validação, JPA/Hibernate, relacionamentos entre entidades, autenticação JWT, testes automatizados e integração contínua.

O código e o arquivo [PERGUNTAS_E_RESPOSTAS.txt](./PERGUNTAS_E_RESPOSTAS.txt) são material de estudo original organizado em torno dos assuntos indicados para a disciplina. A API integra os conceitos em um único domínio; não pretende reproduzir integralmente os PDFs ou os projetos guiados separados.

## Mapa de estudo no código

| Assunto | Onde observar |
|---|---|
| Inicialização e configuração do Spring Boot | `GraosApiApplication` e `pom.xml` |
| API REST, rotas, métodos HTTP e DTOs | pacote `controller` e pacote `dto` |
| Validação de entrada e tratamento de erros | DTOs com Jakarta Validation e `GlobalExceptionHandler` |
| Regras de negócio e transações | pacote `service` |
| JPA, Hibernate e persistência | pacote `model`, pacote `repository` e `application.properties` |
| Relacionamentos muitos-para-um e um-para-muitos | `Lote` e `Produtor` |
| Login, token JWT, autenticação e autorização por scope | `AuthController` e `SecurityConfig` |
| Testes unitários com JUnit 5 e Mockito | `src/test/java` |
| GitHub Actions e integração contínua | `.github/workflows/ci.yml` |

Os arquivos Java incluem comentários explicando a responsabilidade das classes e os principais elementos do fluxo. Use o TXT de perguntas como revisão oral/escrita e consulte a tabela acima para localizar os exemplos.

## Executar e testar

Requisitos: JDK 21 e Maven.

```bash
mvn clean verify
mvn spring-boot:run
```

O primeiro comando compila, testa e verifica o projeto. O segundo inicia a API. O banco H2 em memória é recriado a cada inicialização; os dados não são persistidos depois que a aplicação para.

## Autenticação

Envie `POST /api/auth/login` com um dos JSONs de exemplo:

```json
{"username":"admin","password":"Admin@123"}
```

ou:

```json
{"username":"aluno","password":"Aluno@123"}
```

Use o token retornado nas próximas chamadas:

```http
Authorization: Bearer <accessToken>
```

- `admin`: leitura e escrita de produtores e lotes.
- `aluno`: somente leitura.

As contas são armazenadas em memória apenas para fins didáticos. A chave padrão também é de exemplo; configure `APP_JWT_SECRET` com um segredo forte de pelo menos 32 bytes fora de um ambiente de estudo. Não use essas credenciais ou a chave de exemplo em produção.

## Endpoints

| Método | Endpoint | Ação |
|---|---|---|
| POST | `/api/auth/login` | Autenticar e emitir token |
| GET | `/api/produtores` | Listar produtores |
| GET | `/api/produtores/{id}` | Consultar produtor |
| POST | `/api/produtores` | Cadastrar produtor |
| PUT | `/api/produtores/{id}` | Atualizar produtor |
| DELETE | `/api/produtores/{id}` | Remover produtor sem lotes |
| GET | `/api/lotes` | Listar lotes |
| GET | `/api/lotes/{id}` | Consultar lote |
| POST | `/api/lotes` | Cadastrar lote (estoque inicial zero) |
| PUT | `/api/lotes/{id}` | Atualizar dados do lote |
| POST | `/api/lotes/{id}/movimentacoes` | Registrar entrada ou saída |
| DELETE | `/api/lotes/{id}` | Remover lote com estoque zero |

O cadastro de produtor recebe `nome`, `email` e `municipio`. O cadastro de lote recebe `codigo`, `variedade` e `produtorId`. Uma movimentação recebe `tipo` (`ENTRADA` ou `SAIDA`) e `quantidadeKg` positiva. Saídas não podem exceder o saldo do lote.

Criações retornam `201 Created`, exclusões bem-sucedidas retornam `204 No Content`, recursos ausentes retornam `404`, dados inválidos retornam `400`, conflitos de integridade retornam `409` e requisições sem autorização adequada retornam `401` ou `403`.

## Integração contínua

O workflow [.github/workflows/ci.yml](./.github/workflows/ci.yml) é executado em `push` e `pull_request`. Ele baixa o código, prepara Java 21 com cache do Maven e executa `mvn --batch-mode clean verify`. Assim, falhas de compilação ou testes são detectadas antes de integrar mudanças.
