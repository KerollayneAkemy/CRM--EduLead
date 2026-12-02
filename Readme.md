
# 🎓 EduLead — CRM Educacional

<p align="center">
  <strong>Conectando instituições de ensino a novos alunos.</strong>
</p>

<p align="center">
  <a href="https://edulead.duckdns.org/">
    <img src="https://img.shields.io/badge/Acessar%20sistema-EduLead-2563EB?style=for-the-badge" alt="Acessar EduLead">
  </a>
  <a href="https://www.linkedin.com/in/edulead-524a36430/">
    <img src="https://img.shields.io/badge/LinkedIn-EduLead-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white" alt="LinkedIn EduLead">
  </a>
</p>

O **EduLead** é uma plataforma web de CRM (Customer Relationship Management) voltada a instituições de ensino. Seu objetivo é centralizar a captação e o relacionamento com potenciais alunos, organizando o acompanhamento desde o primeiro contato até a matrícula.

Desenvolvido como projeto acadêmico no **Projeto Prático 2026.2**, o sistema reúne recursos de gestão, acompanhamento comercial, segurança, arquitetura de software e desenvolvimento colaborativo.

## 🌐 Acesse o projeto

- **Aplicação:** [edulead.duckdns.org](https://edulead.duckdns.org/)
- **LinkedIn:** [EduLead](https://www.linkedin.com/in/edulead-524a36430/)
- **Repositório:** [CRM--EduLead](https://github.com/KerollayneAkemy/CRM--EduLead)

## 📌 Visão geral

O EduLead permite que equipes de instituições de ensino mantenham em um só lugar os dados de interessados, cursos, contatos e tarefas. O acompanhamento é organizado por etapas do funil de matrícula e complementado por indicadores no dashboard.

### Funil de matrícula

`Novo interessado` → `Primeiro contato` → `Aguardando retorno` → `Visita/aula experimental` → `Documentação` → `Matrícula realizada` / `Desistiu`

## ✨ Funcionalidades

### Relacionamento e captação
- Cadastro, consulta, edição e exclusão de interessados.
- Acompanhamento dos interessados em lista e no funil de matrículas.
- Atualização da etapa do funil e registro do histórico de mudanças.
- Ficha individual com dados e histórico de interações.
- Atalho para contato por WhatsApp.
- Pesquisa e filtros para localizar registros.

### Cursos e organização
- Cadastro e gerenciamento de cursos.
- Edição e arquivamento de cursos.
- Consulta de cursos arquivados.
- Associação de interessados aos cursos.

### Tarefas e interações
- Criação e acompanhamento de tarefas relacionadas aos interessados.
- Organização de atividades e lembretes.
- Registro e consulta das interações realizadas.

### Dashboard
- Indicadores de interessados, matrículas e desistências.
- Taxa de conversão.
- Tarefas pendentes.
- Distribuição por etapa do funil, curso e origem.
- Contatos recentes.

### Usuários, empresas e permissões
- Autenticação por e-mail e senha com JWT.
- Perfis de acesso **GESTOR** e **ATENDENTE**.
- Área administrativa da plataforma para cadastro e gerenciamento de empresas.
- Isolamento dos dados por empresa (multiempresa/tenant).
- Perfil pessoal e alteração de dados da conta.

### Recursos complementares
- Página pública de apresentação do EduLead e onboarding.
- Assistente interno com provedor de IA configurável.
- Estrutura de anexos privados com armazenamento compatível com Cloudflare R2.
- Tratamento padronizado de erros da API.

> A disponibilidade do assistente de IA e dos anexos depende da configuração das respectivas variáveis de ambiente e credenciais.

## 🧰 Tecnologias utilizadas

| Camada | Tecnologias |
|---|---|
| Front-end | React, JavaScript, JSX, HTML5, CSS3, Vite, Fetch API |
| Back-end | Java 21, Spring Boot 3.4.2, Spring Web, Spring Data JPA, Spring Validation, Spring Security |
| Persistência | MySQL 8, Hibernate/JPA |
| Autenticação | JWT (JJWT), BCrypt |
| Migrações | Flyway — adoção controlada, desabilitada por padrão |
| Arquivos | AWS SDK S3 para integração com Cloudflare R2 |
| Inteligência Artificial | Integração configurável com Gemini |
| Infraestrutura | Docker, Docker Compose, Nginx, Coolify |

## 🏗️ Arquitetura

O back-end utiliza arquitetura em camadas, separando as responsabilidades de entrada, regras de negócio, persistência e segurança.

```text
Requisição HTTP
      ↓
Controller
      ↓
Service
      ↓
Repository
      ↓
MySQL
```

O front-end é uma aplicação React construída com Vite. Em produção, é compilado e servido pelo Nginx; as chamadas `/api` são encaminhadas ao back-end Spring Boot.

### Estrutura do repositório

```text
CRM--EduLead/
├── backend/
│   ├── src/main/java/com/edulead/
│   │   ├── config/       # Configurações, IA, R2 e administração da plataforma
│   │   ├── controller/   # Endpoints REST
│   │   ├── dto/          # Objetos de transferência de dados
│   │   ├── exception/    # Exceções e tratamento global
│   │   ├── model/        # Entidades e enums
│   │   ├── repository/   # Acesso e consultas ao banco
│   │   ├── security/     # JWT, autorização, contexto de tenant e limitadores
│   │   └── service/      # Regras de negócio e integrações
│   ├── src/main/resources/
│   │   ├── db/migration/ # Scripts Flyway
│   │   └── application*.properties
│   └── src/test/         # Testes automatizados
├── frontend/
│   ├── src/components/   # Componentes reutilizáveis
│   ├── src/pages/        # Telas da aplicação
│   ├── src/api.js        # Comunicação com a API
│   ├── Dockerfile
│   └── nginx.conf
├── deploy/               # Modelo de variáveis para produção
├── docs/                 # Documentação operacional e acadêmica
├── docker-compose.coolify.yml
└── Readme.md
```

## 🔐 Segurança e multiempresa

### Autenticação e autorização

1. O usuário envia e-mail e senha para `POST /api/auth/login`.
2. O back-end valida as credenciais e retorna um token JWT.
3. As requisições autenticadas enviam o token no cabeçalho:

```http
Authorization: Bearer <token>
```

As senhas são protegidas com BCrypt. O back-end aplica validação de permissões, limitação de tentativas de login e limitação de chamadas ao assistente. O front-end mantém o JWT em `localStorage`, conforme o contrato atual da aplicação.

### Perfis de acesso

- **GESTOR:** administra usuários, cursos, interessados, tarefas e indicadores da própria empresa.
- **ATENDENTE:** acessa os registros sob sua responsabilidade e os recursos permitidos ao seu perfil.
- **Administradora da plataforma:** permissão adicional vinculada ao e-mail configurado em `PLATFORM_ADMIN_EMAIL`; permite administrar empresas. Não é um cargo de usuário comum.

Os cargos legados `GESTORA` e `ADMIN` são compatibilizados com `GESTOR`.

### Isolamento por empresa

Cada usuário pertence a uma empresa. O back-end determina a empresa a partir da identidade autenticada e aplica esse contexto às consultas e operações de cursos, interessados, tarefas, interações, histórico e anexos.

O cliente não escolhe o `empresa_id`, garantindo que os dados de uma organização não sejam acessados por usuários de outra empresa.

## 🚀 Como executar localmente

### Pré-requisitos

- Java 21
- Maven
- Node.js e npm
- MySQL 8

### 1. Clonar o repositório

```bash
git clone https://github.com/KerollayneAkemy/CRM--EduLead.git
cd CRM--EduLead
```

### 2. Configurar o back-end

Crie um banco MySQL para desenvolvimento e configure as variáveis de ambiente.

Use `backend/.env.example` como referência. O Spring Boot não carrega um arquivo `.env` automaticamente.

Exemplo no PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
$env:DB_URL = "jdbc:mysql://localhost:3306/edulead?createDatabaseIfNotExist=true"
$env:DB_USER = "root"
$env:DB_PASSWORD = "sua-senha-local"
$env:JWT_SECRET = "um-segredo-local-com-pelo-menos-32-caracteres"

cd backend
mvn spring-boot:run
```

A API será iniciada, por padrão, em:

```text
http://localhost:8080
```

### 3. Executar o front-end

Em outro terminal, na raiz do projeto:

```bash
cd frontend
npm install
npm run dev
```

O Vite disponibiliza a aplicação normalmente em:

```text
http://localhost:5173
```

### 4. Executar os testes

```bash
cd backend
mvn test
```

Os testes automatizados cobrem autenticação, autorização, isolamento entre empresas, serviços e regras de negócio.

## 🐳 Implantação

O repositório inclui `docker-compose.coolify.yml`, com serviços para:

- **MySQL 8:** banco de dados com volume persistente.
- **Backend:** aplicação Spring Boot, executada no perfil `prod`.
- **Frontend:** aplicação compilada e servida pelo Nginx.

O deploy está preparado para o **Coolify**. Na configuração descrita pelo projeto, somente o serviço `frontend` deve ser exposto publicamente, na porta interna `80`; banco e back-end permanecem na rede interna do Compose.

Consulte os guias antes de publicar ou alterar o ambiente:

- [Implantação no Coolify](docs/DEPLOY_COOLIFY.md)
- [Operação do back-end](docs/OPERACAO_BACKEND.md)
- [Variáveis de produção](deploy/production.env.example)

### Variáveis de ambiente

As configurações são fornecidas por variáveis de ambiente. Entre as principais:

| Variável | Finalidade |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexão do back-end com MySQL |
| `JWT_SECRET` | Segredo de assinatura JWT |
| `CORS_ALLOWED_ORIGIN` | Origens autorizadas |
| `PLATFORM_ADMIN_EMAIL` | E-mail da conta administradora da plataforma |
| `R2_ENABLED` e variáveis `R2_*` | Configuração opcional de anexos |
| `AI_ENABLED`, `AI_PROVIDER`, `GEMINI_API_KEY`, `AI_MODEL` | Configuração opcional do assistente |

Use `backend/.env.example` para desenvolvimento e `deploy/production.env.example` como referência de produção.

**Não publique senhas, tokens, chaves de IA ou credenciais de armazenamento.**

### Banco de dados e Flyway

O perfil `dev` utiliza `ddl-auto=update` e pode habilitar dados de demonstração. O perfil `prod` utiliza `ddl-auto=validate`, não carrega dados de demonstração e exige um schema previamente preparado.

O Flyway está incluído, mas desabilitado por padrão. As migrations existentes exigem validação e aplicação controlada em uma cópia do banco antes de qualquer execução em produção.

Consulte `docs/OPERACAO_BACKEND.md`. Não habilite migrations diretamente em uma base com dados sem backup e validação.

## 📚 Documentação

A pasta [`docs/`](docs/) reúne documentação técnica e acadêmica, incluindo:

- Modelo C4 e diagramas de contexto/containers.
- Diagramas de casos de uso, atividades, classes e sequência.
- Business Model Canvas e proposta de valor.
- Elaboração de custos.
- Gerenciamento de qualidade e recursos humanos.
- Organograma.
- Matriz operacional 5W2H.
- Matriz de probabilidade e impacto.

Os materiais estão organizados por avaliação em [`docs/av1/`](docs/av1/) e [`docs/av2/`](docs/av2/).

## 👥 Equipe

| Integrante | Responsabilidade |
|---|---|
| Ana | Front-end e UX/UI |
| Kerollayne | Back-end e banco de dados |
| Emily | Arquitetura e requisitos |

## 🎓 Contexto acadêmico

**Projeto Prático 2026.2** — desenvolvimento de um CRM educacional para apoiar a captação e o acompanhamento de potenciais alunos em instituições de ensino.

## 📈 Status do projeto

**Versão funcional publicada — em evolução.**

O projeto reúne autenticação, gestão de empresas e usuários, interessados, cursos, funil de matrículas, interações, tarefas e dashboard. Integrações opcionais e infraestrutura são configuradas por ambiente.

---

<p align="center">
  <strong>EduLead</strong><br>
  <em>Conectando instituições a novos alunos.</em>
</p>
