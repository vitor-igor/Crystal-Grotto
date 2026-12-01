## SQL gerado pelo Hibernate

Na Criteria API, os filtros são adicionados à consulta somente quando são informados. Quando há mais de um filtro, o Hibernate combina as condições com `AND` na cláusula `WHERE`.

Por exemplo, com situação, período, orçamento mínimo e caverna preenchidos, o SQL fica equivalente a:

```sql
SELECT e.*
FROM tb_expedicao e
WHERE e.situacao = ?
  AND e.data_prevista_inicio >= ?
  AND e.data_prevista_inicio <= ?
  AND e.orcamento_aprovado >= ?
  AND e.caverna_id = ?
ORDER BY e.id_expedicao ASC;
```

Os `?` são parâmetros enviados pelo Hibernate. Se um filtro não for preenchido, sua condição não entra no `WHERE`. O período compara a data de início prevista da expedição, e o filtro de caverna usa a chave estrangeira `caverna_id`. Como não há `JOIN` com coleções nessa consulta, não ocorre multiplicação de linhas e não é necessário usar `DISTINCT`. Para a paginação, também é executada uma consulta de contagem com os mesmos filtros. O SQL acima é uma representação equivalente; aliases e formatação podem variar conforme a versão do Hibernate.

## Autenticação e autorização com JWT

Escolhemos JWT em uma API **stateless**, ou seja, o servidor não mantém sessão HTTP. No login, o `AuthenticationManager` valida o usuário consultando o PostgreSQL; a senha armazenada é um hash BCrypt, verificado pelo `PasswordEncoder`. Com as credenciais corretas, a aplicação emite um token JWT assinado com HS256, contendo o identificador do usuário, login, perfis, emissor, audiência e horário de expiração.

Nas próximas requisições, o cliente envia o token no cabeçalho `Authorization: Bearer`. O Spring Security valida sua assinatura e suas claims com o `JwtDecoder`. Em seguida, o conversor identifica o usuário pelo ID do token, consulta seus dados e perfis no banco e transforma esses perfis em autoridades usadas na autorização.

As consultas de cavernas e expedições são permitidas aos perfis `CONSULTA`, `PESQUISADOR` e `ADMINISTRADOR`. Criação, alteração e exclusão exigem `PESQUISADOR` ou `ADMINISTRADOR`; o gerenciamento de usuários é exclusivo do `ADMINISTRADOR`. Essas regras ficam no `SecurityFilterChain` e também são aplicadas com `@PreAuthorize` nos controladores. Sem token válido, a API retorna `401`; com token válido, mas sem permissão, retorna `403`.
