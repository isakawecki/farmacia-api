# Farmácia API - Sistema de Gerenciamento de Farmácia (SENAI)

## Feito por Evelyn e Isabella

Aplicação backend desenvolvida em **Java 25** e **Spring Boot** para controle de medicamentos, estoque, clientes e vendas farmacêuticas (com validação de receita médica/CRM e validade).

## Tecnologias Utilizadas
- Java 25 & Spring Boot
- Spring Web MVC (API REST)
- Spring Data JPA & Banco em memória H2
- Spring Security + OAuth2 Resource Server (Autenticação JWT)
- Bean Validation (`jakarta.validation`) + Tratamento Global de Exceções (`@RestControllerAdvice`)
- JUnit 5 & Mockito (Testes unitários das regras de negócio)
- GitHub Actions (Pipeline CI)

## Como Executar
```bash
./mvnw spring-boot:run
```
Para rodar os testes automatizados:
```bash
./mvnw test
```

## Autenticação (JWT)
Faça `POST /api/auth/login` com uma das credenciais abaixo para obter o Bearer Token:
- **Farmacêutico (Acesso total):** `{"username": "farmaceutico", "password": "Farma@123"}`
- **Atendente (Leitura de medicamentos + Clientes e Vendas):** `{"username": "atendente", "password": "Atend@123"}`

## Principais Endpoints
- `POST /api/auth/login` - Gera token JWT
- `GET / POST / PUT / DELETE /api/medicamentos` - CRUD de medicamentos e consulta por nome (`?nome=dipirona`)
- `GET / POST / PUT / DELETE /api/clientes` - CRUD de clientes
- `GET / POST /api/vendas` - Registro de vendas com baixa automática de estoque, verificação de validade e exigência de CRM
