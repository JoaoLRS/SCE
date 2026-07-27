# SCE — Sistema de Consulta Eleitoral

Aplicação web para consulta de dados eleitorais do estado de Pernambuco, com mapa interativo, importação de dados CSV/JSON e controle de acesso.

## Tecnologias

- **Backend**: Java 21, Spring Boot 3.5, Spring Security, Spring Data JPA
- **Frontend**: Vue.js 3, Bootstrap 5, Leaflet.js
- **Banco de Dados**: PostgreSQL 16
- **Infraestrutura**: Docker, Docker Compose

## Pré-requisitos

- Docker e Docker Compose instalados
- Git

## Como rodar

1. Clone o repositório:
   ```bash
   git clone https://github.com/JoaoLRS/SCE.git
   cd SCE
   ```

2. (Opcional) Edite o arquivo `.env` com suas credenciais do banco:
   ```env
   POSTGRES_DB=sce
   POSTGRES_USER=postgres
   POSTGRES_PASSWORD=postgres
   ```

3. Suba os containers:
   ```bash
   docker-compose up --build
   ```

4. Acesse a aplicação:
   - **Frontend**: http://localhost:3000
   - **Backend (API)**: http://localhost:8080
   - **Banco de dados**: localhost:5432

## Login padrão

| Campo | Valor |
|---|---|
| CPF | `00000000000` |
| Senha | `1234` |

## Estrutura do Projeto

```
SCE/
├── backend/         ← API REST (Spring Boot + Gradle)
├── frontend/        ← Interface web (Vue.js + Vite)
├── etc/             ← Documentação, planos e dados de referência
├── docker-compose.yml
├── .env
└── .gitignore
```