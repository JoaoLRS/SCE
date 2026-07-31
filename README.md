# SCE — Sistema de Consulta Eleitoral (Pernambuco)

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Vue.js](https://img.shields.io/badge/Vue.js-3-4fc08d.svg)](https://vuejs.org/)
[![Vite](https://img.shields.io/badge/Vite-5-646cff.svg)](https://vitejs.dev/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ed.svg)](https://www.docker.com/)

Aplicação web completa para **consulta, mapeamento e gestão de dados eleitorais do Estado de Pernambuco**. O sistema permite visualizar locais de votação georreferenciados em mapa interativo com suporte a *Marker Clustering*, realizar buscas por Polo-Sede, Zona e Seção Eleitoral, controlar usuários e importar cargas de dados CSV/JSON.

---

## 🏛️ Arquitetura Modular do Projeto

O sistema é construído sobre uma arquitetura modular de primeiro nível, facilitando a manutenção e a orquestração de containers:

```text
SCE/
├── backend/            ← Módulo Backend (API REST Spring Boot, Java 21 LTS, Gradle)
├── frontend/           ← Módulo Frontend (Interface SPA Vue.js 3 + Vite, Bootstrap 5, Leaflet)
├── docker-compose.yml  ← Orquestrador dos Módulos (db + backend + frontend)
├── .env                ← Configurações de ambiente para banco de dados e containers
├── como_rodar.md       ← Guia detalhado passo a passo de clonagem e execução
└── README.md           ← Visão geral do projeto
```

> 💡 **Reconhecimento Automático na IDE**: Ao clonar o repositório e abrir a pasta raiz `SCE` no **IntelliJ IDEA**, a IDE reconhece automaticamente os módulos **`backend`** e **`frontend`** de forma nativa via arquivos `.idea/modules.xml` e `frontend/frontend.iml`.

---

## 🛠️ Tecnologias Utilizadas

### Módulo Backend (`backend/`)
- **Linguagem**: Java 21 LTS
- **Framework**: Spring Boot 3.5
- **Segurança**: Spring Security (Sessão & Hash BCrypt)
- **Persistência**: Spring Data JPA & PostgreSQL 16
- **Parser de Arquivos**: OpenCSV & Jackson

### Módulo Frontend (`frontend/`)
- **Framework**: Vue.js 3 (Composition API) & Vue Router 4
- **Build Tool**: Vite 5
- **Mapa Interativo**: Leaflet.js 1.9 & Leaflet.markercluster
- **UI & Estilização**: Bootstrap 5 & Bootstrap Icons

### Infraestrutura
- Docker & Docker Compose (Containerização multi-stage)

---

## 🚀 Como Rodar o Projeto

Para visualizar o guia completo de execução e instruções de desenvolvimento, consulte o arquivo **[como_rodar.md](file:///c:/projetos/SCE/como_rodar.md)**.

### Execução Rápida (Docker Compose):

1. **Clone o repositório**:
   ```bash
   git clone https://github.com/JoaoLRS/SCE.git
   cd SCE
   ```

2. **Inicie os módulos com Docker**:
   ```bash
   docker-compose up --build
   ```

3. **Acesse a aplicação no navegador**:
   - **Frontend (Interface Web)**: [http://localhost:3000](http://localhost:3000)
   - **Backend (API REST)**: [http://localhost:8080](http://localhost:8080)
   - **Banco de Dados**: `localhost:5432`

---

## 🔑 Credenciais Padrão do Administrador

Ao subir a aplicação pela primeira vez, o banco de dados é populado com o usuário Admin:

| Campo | Valor Padrão |
|---|---|
| **CPF** | `00000000000` |
| **Senha** | `1234` |
| **Estado** | `PE` |
| **Perfil** | `ADMIN` |

---

## 📄 Licença

Este projeto é desenvolvido para fins educacionais e de gestão de consulta eleitoral.