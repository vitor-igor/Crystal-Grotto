# Crystal Grotto — API REST

Projeto da disciplina Programação para a Web 3 (IFPB), baseado no modelo de expedições científicas subterrâneas da primeira etapa.

## Tecnologias

- Java 21
- Spring Boot 4.1.2
- Spring MVC (Web MVC)
- Spring Data JPA / Hibernate
- PostgreSQL
- Jakarta Bean Validation
- Spring Security, OAuth2 Resource Server e JWT Bearer

## Configuração do banco

Crie previamente o banco `crystal-grotto` no PostgreSQL e configure as variáveis de ambiente usadas pela aplicação:

```bash
export DB_URL='jdbc:postgresql://localhost:5432/crystal-grotto'
export DB_USERNAME='postgres'
export DB_PASSWORD='sua_senha'
```

## Executar

Na raiz do projeto:

```bash
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd spring-boot:run`.

A aplicação será iniciada na porta `8080`, por padrão.

## Ferramentas da primeira etapa

A carga inicial e as consultas demonstrativas foram adaptadas para usar o `EntityManager` gerenciado pelo Spring. Ambas estão desabilitadas por padrão:

- Para executar os dados de demonstração, inicie com `--app.seed.enabled=true`. **Use essa opção somente em um banco vazio**, pois a carga não foi projetada para ser repetida sobre dados já existentes.
- Para executar as consultas demonstrativas, inicie com `--app.queries.enabled=true`.

Exemplo:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--app.queries.enabled=true"
```

## Segurança e autenticação

A API utiliza autenticação **stateless com JWT Bearer**. O fluxo segue a implementação discutida nas aulas: o endpoint de login recebe as credenciais, o `AuthenticationManager` delega a autenticação ao `UserDetailsService` e ao `PasswordEncoder`, e somente após o sucesso o serviço emite o token com `JwtEncoder`. Nas requisições seguintes, o Resource Server valida o token com `JwtDecoder`, converte a identidade em um `Authentication` e aplica as regras de autorização.

### Configuração inicial

A entidade `Usuario` e a tabela de perfis são criadas pelo Hibernate (`ddl-auto=update`). As senhas são persistidas exclusivamente como hashes BCrypt.

1. Copie `.env.example` para `.env` somente se ainda não tiver um arquivo local.
2. Preencha as variáveis do banco e gere uma chave HMAC-SHA256:

```bash
openssl rand -base64 32
```

3. Coloque o resultado em `JWT_SECRET`. A chave precisa representar pelo menos 32 bytes depois da decodificação Base64. Não versione nem compartilhe `.env`.
4. Para criar o primeiro administrador, configure no `.env`:

```bash
APP_BOOTSTRAP_ADMIN_ENABLED=true
APP_BOOTSTRAP_ADMIN_LOGIN=admin
APP_BOOTSTRAP_ADMIN_PASSWORD='defina-uma-senha-forte'
```

O inicializador cria o administrador com BCrypt. Ele não redefine uma senha já cadastrada. Depois do primeiro início bem-sucedido, desabilite o bootstrap (`APP_BOOTSTRAP_ADMIN_ENABLED=false`).

Carregue as variáveis e inicie a aplicação:

```bash
set -a
source .env
set +a
./mvnw spring-boot:run
```

> O Spring Boot não carrega `.env` automaticamente. O comando `source` acima carrega as variáveis no shell. O `.env` local não faz parte do repositório.

### Fluxo JWT

1. `POST /api/auth/login` recebe `login` e `senha` em JSON.
2. `AuthenticationManager` autentica as credenciais por meio de `UserDetailsService`, `DaoAuthenticationProvider` e `BCryptPasswordEncoder`.
3. `AutenticacaoService` monta as claims (`iss`, `sub`, `aud`, `iat`, `exp`, login e perfis) e emite o JWT HS256 com `JwtEncoder`.
4. As chamadas protegidas enviam `Authorization: Bearer <token>`.
5. `JwtDecoder` verifica assinatura, emissor, audiência e validade temporal. `JwtUsuarioConverter` recupera o usuário pelo ID em `sub` e carrega seus perfis atuais do banco para gerar as authorities `ROLE_*`.

O token dura 900 segundos (15 minutos), conforme `app.jwt.expiration-seconds` em `application.properties`. O payload JWT é assinado, não criptografado; portanto, não coloque senhas ou segredos nas claims.

### Perfis e permissões

| Recurso/operação | Perfis permitidos |
|---|---|
| Consultar cavernas e expedições (`GET`) | `CONSULTA`, `PESQUISADOR`, `ADMINISTRADOR` |
| Criar, atualizar e remover cavernas/expedições | `PESQUISADOR`, `ADMINISTRADOR` |
| Cadastrar usuários (`POST /api/usuarios`) | `ADMINISTRADOR` |
| Login (`POST /api/auth/login`) | Público |
| Swagger UI e OpenAPI | Público |

As regras são aplicadas no `SecurityFilterChain` e reforçadas por `@PreAuthorize` nos métodos de escrita dos controladores. As rotas não explicitamente liberadas são negadas por padrão. As respostas de segurança mantêm o formato JSON da API: ausência ou token inválido gera `401`; token válido sem o perfil necessário gera `403`.

### Endpoints de autenticação e usuários

**Login:**

```bash
curl -i -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"login":"admin","senha":"sua-senha"}'
```

A resposta contém `accessToken`, `tokenType` (`Bearer`) e `expiresIn` (segundos). Envie o token em cada chamada protegida:

```bash
curl -i http://localhost:8080/api/cavernas \
  -H 'Authorization: Bearer SEU_TOKEN'
```

**Cadastro de usuário (somente ADMINISTRADOR):**

```bash
curl -i -X POST http://localhost:8080/api/usuarios \
  -H 'Authorization: Bearer SEU_TOKEN_ADMIN' \
  -H 'Content-Type: application/json' \
  -d '{"login":"consulta.demo","senha":"senha-forte-123","perfis":["CONSULTA"]}'
```

Os perfis aceitos são `ADMINISTRADOR`, `PESQUISADOR` e `CONSULTA`. O endpoint de cadastro é protegido para evitar que usuários anônimos escolham seus próprios privilégios.

### Testes no Postman

Importe `postman/Crystal-Grotto.postman_collection.json` e `postman/Crystal-Grotto-Local.postman_environment.json`. Selecione o ambiente **Crystal Grotto - Local** e preencha `adminPassword`, `consultaPassword` e `pesquisadorPassword` com senhas locais de pelo menos 8 caracteres.

Execute na ordem:

1. Na pasta **Autenticação - ADMINISTRADOR**, teste o acesso sem token (`401`), as credenciais inválidas (`401`), faça login do administrador e cadastre usuários `CONSULTA` e `PESQUISADOR`.
2. Execute as pastas **Cavernas** e **Expedições** enquanto o token de administrador está ativo. As requisições herdam `Bearer {{token}}` da coleção.
3. Na pasta **Autorização - PESQUISADOR**, faça login como `PESQUISADOR`; a criação e a remoção da caverna de demonstração devem retornar `201` e `204`.
4. Na pasta **Autorização - CONSULTA**, faça login como `CONSULTA`. A listagem deve retornar `200`; tentativas de escrita e cadastro de usuários devem retornar `403`.

O login armazena o token automaticamente na variável `token`. A pasta de consulta substitui essa variável pelo token de `CONSULTA`; para voltar a testar operações de escrita, execute novamente **Login como administrador** ou autentique-se como `PESQUISADOR`. Os logins de demonstração precisam ser únicos: em uma segunda execução, altere os valores das variáveis de login ou use uma base limpa para recriar os usuários.

## Observações da etapa

- As entidades e os mapeamentos JPA da primeira etapa foram mantidos; a entidade `Usuario` é específica para credenciais e perfis da API.
- As consultas nomeadas de `META-INF/orm.xml` continuam sendo carregadas por `spring.jpa.mapping-resources`.
- A antiga configuração `META-INF/persistence.xml` foi removida porque a conexão e as propriedades JPA agora são gerenciadas pelo Spring Boot.
- O `open-in-view` está desabilitado. Os serviços carregam as associações necessárias e convertem as entidades em DTOs dentro do limite transacional.
- A chave JWT e as credenciais do administrador são configuradas por variáveis de ambiente e não devem ser versionadas.
