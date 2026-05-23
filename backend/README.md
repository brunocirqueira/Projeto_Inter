# Bio-Tech API (Spring Boot)

Backend REST para o projeto Bio-Tech com entidades JPA, repositórios, serviços e controllers.

## Requisitos

- Java 17 ou superior
- Maven (ou use o Maven Wrapper se estiver instalado no projeto)

## Como executar

```bash
cd backend
mvn spring-boot:run
```

A API sobe em **http://localhost:8080**.

Console H2 (banco em arquivo): http://localhost:8080/h2-console  
JDBC URL: `jdbc:h2:file:./data/biotech` | usuário: `sa` | senha: (vazio)

## Endpoints

| Método | Rota | Descrição |
|--------|------|-----------|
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

## Pacote `entities`

- **Usuario** — `@Entity` com atributos, getters/setters e métodos `registrarVisita()`, `atualizarPerfil()`, `adicionarMedicao()`
- **Medicao** — `@Entity` com `criarAvaliacao()` e `calcularMetricas()` delegando ao calculador

## Front-end

Abra as páginas HTML com um servidor local (evita bloqueio de CORS em alguns navegadores):

```bash
npx serve .
```

Ou use a extensão **Live Server** no VS Code/Cursor na pasta do projeto.
