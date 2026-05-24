# Bio-Tech API (Spring Boot)

Backend REST para o projeto Bio-Tech: entidades JPA, repositórios, serviços e controllers.

Documentação geral do repositório: [README.md](../README.md) · Deploy: [docs/DEPLOY.md](../docs/DEPLOY.md)

## Requisitos

- Java 17 ou superior
- Maven 3.8+

## Como executar

```bash
cd api-backend
mvn spring-boot:run
```

A API sobe em **http://localhost:8080**.

Console H2 (apenas desenvolvimento): http://localhost:8080/h2-console  

| Campo    | Valor |
|----------|--------|
| JDBC URL | `jdbc:h2:file:~/.biotech-app/data/biotech` (ajuste `~` para seu usuário) |
| Usuário  | `sa` |
| Senha    | (vazio) |

Arquivo de configuração: `src/main/resources/application.properties`  
Modelo para produção: `application.properties.example`

## Endpoints

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/api/health` | Status da API |
| POST | `/api/auth/cadastro` | Criar conta |
| POST | `/api/auth/login` | Login |
| PUT | `/api/auth/redefinir-senha` | Redefinir senha |
| GET | `/api/usuarios/me` | Perfil (header `X-User-Email`) |
| PUT | `/api/usuarios/perfil` | Atualizar nome |
| GET | `/api/medicoes` | Listar avaliações |
| POST | `/api/medicoes` | Nova avaliação |
| DELETE | `/api/medicoes/{id}` | Excluir uma medição |
| DELETE | `/api/medicoes` | Limpar histórico |

## Avaliação antropométrica (sem bioimpedância)

Cálculos em `com.biotech.calculos.AvaliacaoAntropometricaCalculator`:

| Métrica | Fórmula |
|---------|---------|
| IMC | peso / altura(m)² |
| TMB | Mifflin-St Jeor (M: +5, F: −161) |
| % gordura | Deurenberg: (1,20×IMC) + (0,23×idade) − (10,8×sexo) − 5,4 (sexo: 1=M, 0=F) |
| Massa gorda | peso × (%gordura/100) |
| Massa magra | peso − massa gorda |
| Água (L) | massa magra × 0,732 |
| Água (%) | (água L / peso) × 100 |

Testes: `mvn test`

## Pacote `entities`

- **Usuario** — cadastro, perfil, medições
- **Medicao** — `criarAvaliacao()` e métricas via calculador

## Front-end

Na raiz do repositório:

```bash
npx --yes serve .
```

Abra `login.html`. O front usa `config.js` para a URL da API (`http://localhost:8080/api` por padrão).
