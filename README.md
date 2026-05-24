# Projeto Inter — Bio-Tech

Aplicação web de **avaliação antropométrica** (IMC, TMB, percentual de gordura, massa magra, hidratação) com front-end estático e API REST em Spring Boot.

Repositório: [github.com/brunocirqueira/Projeto_Inter](https://github.com/brunocirqueira/Projeto_Inter)

## Estrutura do projeto

```
Projeto_Inter/
├── api-backend/          # API Spring Boot (Java 17 + Maven + H2)
├── api.js, config.js     # Cliente HTTP e URL da API
├── Bio-Tech.html         # Dashboard principal (após login)
├── login.html            # Entrada
├── cadastro.html         # Nova conta
├── Rsenha.html           # Redefinir senha
└── docs/DEPLOY.md        # Guia de publicação (GitHub Pages + API)
```

## Requisitos

| Camada      | Ferramenta                          |
|------------|--------------------------------------|
| Backend    | Java 17+, Maven 3.8+                 |
| Frontend   | Navegador moderno + servidor estático |
| Opcional   | Node.js (`npx serve`) ou Live Server |

## Como rodar localmente

### 1. Backend (porta 8080)

```bash
cd api-backend
mvn spring-boot:run
```

- API: http://localhost:8080  
- Health: http://localhost:8080/api/health  
- Console H2 (somente desenvolvimento): http://localhost:8080/h2-console  

Dados H2 ficam em `%USERPROFILE%\.biotech-app\data\` (Windows) ou `~/.biotech-app/data/` (Linux/macOS).

### 2. Frontend

Na **raiz** do repositório:

```bash
npx --yes serve .
```

Abra http://localhost:3000/login.html (a porta pode variar).

A URL da API está em `config.js` (`apiBase: "http://localhost:8080/api"`). Para outro host, edite esse arquivo ou use `config.example.js` como referência.

## Funcionalidades

- Cadastro, login e redefinição de senha
- Perfil do usuário
- Registro de medições com cálculos antropométricos (fórmulas Deurenberg, Mifflin-St Jeor, etc.)
- Gráficos de evolução no dashboard (`Bio-Tech.html`)

Detalhes dos endpoints e fórmulas: [api-backend/README.md](api-backend/README.md).

## CI/CD no GitHub

| Workflow | Arquivo | O que faz |
|----------|---------|-----------|
| **CI** | `.github/workflows/ci.yml` | `mvn verify` no `api-backend` a cada push/PR |
| **Pages** | `.github/workflows/pages.yml` | Publica o front-end estático no GitHub Pages |

Para ativar o **GitHub Pages**: repositório → **Settings** → **Pages** → Source: **GitHub Actions**.

O front publicado ainda precisa de uma API em produção; configure `config.js` com a URL real (veja [docs/DEPLOY.md](docs/DEPLOY.md)).

## Segurança

- Não commite `.env`, senhas reais ou `config.local.js`.
- `application.properties` usa H2 local com senha vazia — adequado só para **desenvolvimento**.
- Em produção, desative o console H2 e use banco gerenciado (PostgreSQL, etc.) — veja `application.properties.example`.

## Equipe / licença

Projeto acadêmico (Projeto Inter). Ajuste créditos e licença conforme orientação da instituição.
