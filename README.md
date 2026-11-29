# Crystal Grotto — API REST

Projeto da disciplina Programação para a Web 3 (IFPB), baseado no modelo de expedições científicas subterrâneas da primeira etapa.

## Tecnologias

- Java 21
- Spring Boot 4.1.2
- Spring MVC (Web MVC)
- Spring Data JPA / Hibernate
- PostgreSQL
- Jakarta Bean Validation
- Spring Security e OAuth2 Resource Server (a configuração de autenticação JWT será desenvolvida na próxima etapa)

## Configuração do banco

Crie previamente o banco `crystal-grotto` no PostgreSQL e configure as variáveis de ambiente usadas pela aplicação:

```bash
export DB_URL='jdbc:postgresql://localhost:5432/crystal-grotto'
export DB_USERNAME='postgres'
export DB_PASSWORD='sua_senha'
```

A aplicação não cria o banco. A propriedade `spring.jpa.hibernate.ddl-auto=validate` faz o Hibernate validar o mapeamento das entidades em relação ao esquema existente, sem criar, alterar ou remover tabelas. Caso a validação falhe, é necessário verificar a compatibilidade entre o esquema do PostgreSQL e os mapeamentos JPA antes de mudar essa estratégia.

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

## Observações desta etapa

- As entidades e os mapeamentos JPA da primeira etapa foram mantidos.
- As consultas nomeadas de `META-INF/orm.xml` continuam sendo carregadas por `spring.jpa.mapping-resources`.
- A antiga configuração `META-INF/persistence.xml` foi removida porque a conexão e as propriedades JPA agora são gerenciadas pelo Spring Boot.
- O `open-in-view` está desabilitado. Nas próximas etapas, os serviços deverão carregar as associações necessárias e converter as entidades em DTOs dentro do limite transacional.
- O Spring Security está incluído como dependência para a etapa de autenticação. Enquanto a `SecurityFilterChain` específica não for criada, o Spring Boot usa a segurança automática padrão e imprime uma senha temporária no log; essa configuração será substituída quando implementarmos JWT e as regras de autorização.
