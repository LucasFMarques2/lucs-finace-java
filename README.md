# LucksFinance — API

API de finanças pessoais: faturas, pagamentos, resumo do mês e períodos.

**Stack:** Java + Spring Boot, Spring Security (JWT), Spring Data JPA, MySQL, MapStruct.

## Como rodar

1. Crie um arquivo `.env` na raiz (use o `.env.exemple` como base):

   ```
   DB_URL=jdbc:mysql://localhost:3306/lucksfinance
   DB_USER=root
   DB_PASSWORD=sua_senha
   JWT_SECRET=um_texto_longo_e_aleatorio
   PORT=8080
   FRONTEND_URL=http://localhost:5173
   ```

2. Suba a aplicação:

   ```bash
   ./mvnw spring-boot:run
   ```

A API fica em `http://localhost:8080` e a documentação em `http://localhost:8080/swagger-ui.html`.

## Rotas

Todas exigem o header `Authorization: Bearer <token>`, menos login, cadastro e `GET /ligar`.

| Recurso | Rotas |
|---|---|
| Autenticação | `POST /auth/registro` · `POST /auth/login` |
| Usuário | `GET /usuario` · `PUT /usuario` · `PATCH /usuario` · `PATCH /usuario/senha` |
| Faturas | `GET /fatura` · `GET /fatura/{id}` · `POST /fatura` · `PUT /fatura/{id}` · `PATCH /fatura/{id}` · `DELETE /fatura/{id}` |
| Pagamentos | `GET /pagamento` · `GET /pagamento/{id}` · `POST /pagamento` · `PUT /pagamento/{id}` · `PATCH /pagamento/{id}` · `DELETE /pagamento/{id}` |
| Registro mensal | `GET /registro-mensal?ano=2026&mes=12` |
| Períodos | `GET /periodos?ano=2026&mes=12` · `GET /periodos/{id}` · `POST /periodos` · `PUT /periodos/{id}` · `DELETE /periodos/{id}` |

Datas usam o formato `dd/MM/yyyy`.

**Período fixo:** com `"fixed": true`, o período se repete nos próximos meses. `PUT` e `DELETE /periodos/{id}?ano=2027&mes=3`
valem do mês informado em diante; os meses anteriores não mudam.

## Testes

```bash
./mvnw test
```

## Deploy

O projeto tem um `Dockerfile` pronto para o Render. O passo a passo está no `DEPLOY.md` do frontend.

O Render grátis desliga o servidor após 15 minutos sem requisições. Para evitar isso, a função `ligar`
(`infra/keepAlive/KeepAliveService.java`) chama `GET /ligar` pelo endereço público a cada 10 minutos.
Para mudar o intervalo, defina `KEEP_ALIVE_INTERVAL` no Render (ex.: `12m`).
