# Guia de Execução do SCE — Sistema de Consulta Eleitoral

Este guia explica detalhadamente o passo a passo para clonar, abrir no IntelliJ/IDE e executar os módulos **Backend** e **Frontend** do **SCE Pernambuco**.

---

## 🚀 1. Clonando o Repositório

No terminal, execute:

```bash
git clone https://github.com/JoaoLRS/SCE.git
cd SCE
```

*(Opcional)* Copie o arquivo de variáveis de ambiente de exemplo:
```bash
cp .env.example .env
cp frontend/.env.example frontend/.env
```

---

## 🧱 2. Estrutura Modular e Reconhecimento Automático na IDE

O projeto é organizado com arquitetura modular de primeiro nível:

```text
SCE/
├── backend/            ← Módulo Backend (API REST Spring Boot + Gradle, Java 25)
├── frontend/           ← Módulo Frontend (SPA Vue.js 3 + Vite)
├── docker-compose.yml  ← Orquestrador dos Módulos
├── .env                ← Variáveis de ambiente padrão do banco e serviços
├── como_rodar.md       ← Este guia de execução
└── README.md           ← Documentação principal
```

### 💡 Reconhecimento no IntelliJ IDEA:
Ao abrir a pasta raiz `SCE` no **IntelliJ IDEA**, a IDE reconhece automaticamente a estrutura graças às configurações versionadas em `.idea/modules.xml` e `frontend/frontend.iml`:
- **Módulo `backend`**: Reconhecido como Módulo Gradle/Java com tarefas de build e compilação.
- **Módulo `frontend`**: Reconhecido como Módulo Web (SPA Node/Vue.js) com diretórios `dist` e `node_modules` gerenciados.

---

## 🐳 3. Como Rodar (Forma Recomendada — Docker Compose)

A forma mais rápida e garantida de subir toda a aplicação (Banco + Backend + Frontend) é utilizando o Docker Compose.

### Passo 1: Subir os Módulos
Na raiz do projeto (`SCE/`), execute:

```bash
docker-compose up --build
```

*(Caso queira rodar em segundo plano, adicione `-d`: `docker-compose up --build -d`)*

### Passo 2: Acessar os Serviços
Após os containers inicializarem:

| Módulo / Serviço | URL de Acesso | Descrição |
|---|---|---|
| **Frontend (Interface Web)** | [http://localhost:3000](http://localhost:3000) | Aplicação SPA em Vue 3 com mapa interativo |
| **Backend (API REST)** | [http://localhost:8080](http://localhost:8080) | Endpoints REST da API em Spring Boot |
| **Banco de Dados (PostgreSQL)** | `localhost:5432` | Banco `sce`, Usuário `postgres`, Senha `postgres` |

---

## 💻 4. Como Rodar os Módulos em Modo Desenvolvimento (Sem Docker)

Se preferir rodar os módulos diretamente no seu ambiente local durante o desenvolvimento:

### ⚙️ Módulo Backend (Java / Spring Boot)
1. Certifique-se de ter um banco PostgreSQL rodando localmente na porta `5432` com o banco `sce` criado.
2. Navegue até a pasta do módulo backend:
   ```bash
   cd backend
   ```
3. Execute o servidor Spring Boot:
   - **Windows**:
     ```powershell
     .\gradlew.bat bootRun
     ```
   - **Linux / Mac**:
     ```bash
     ./gradlew bootRun
     ```

### 🎨 Módulo Frontend (Vue.js 3 / Vite)
1. Certifique-se de ter o Node.js (v18+) instalado.
2. Navegue até a pasta do módulo frontend:
   ```bash
   cd frontend
   ```
3. Instale as dependências:
   ```bash
   npm install
   ```
4. Inicie o servidor de desenvolvimento Vite:
   ```bash
   npm run dev
   ```
5. Acesse [http://localhost:3000](http://localhost:3000).

---

## 🔑 5. Primeiro Acesso e Credenciais Padrão

O sistema gera automaticamente o usuário Administrador na primeira execução do banco de dados:

- **CPF**: `00000000000`
- **Senha**: `1234`
- **Estado predefinido**: Pernambuco (`PE`)

---

## 📂 6. Carga Inicial dos Dados Eleitorais

Para carregar os dados georreferenciados no mapa:

1. Faça login na aplicação em [http://localhost:3000/login](http://localhost:3000/login) com o usuário Administrador.
2. Acesse o menu **Importação de Dados** (`/admin/importacao`).
3. Faça o upload dos arquivos de carga da pasta de referência `etc/`:
   - **Polos-Sede**: `polos-sede.csv`
   - **Zonas Eleitorais**: `zona-sedes.csv`
   - **Seções Eleitorais**: `secao.csv`
   - **Locais de Votação**: `locaisJSON.json`
4. Acesse o **Mapa Eleitoral** na tela principal (`/`) para visualizar os marcadores e grupos de seções clusterizados!
