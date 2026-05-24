# Guia de deploy — Bio-Tech

O projeto tem duas partes: **front estático** (HTML/CSS/JS) e **API Spring Boot**. Em produção, publique-as separadamente e aponte o front para a URL da API.

## 1. Front-end (GitHub Pages)

### Automático (recomendado)

1. Faça push na branch `master` ou `main`.
2. Em **Settings → Pages**, escolha **Source: GitHub Actions**.
3. O workflow `.github/workflows/pages.yml` publica apenas os arquivos do front (`*.html`, `*.css`, `*.js`).

### URL da API no Pages

Edite `config.js` **antes do push** (ou no branch de deploy) com a URL pública da API:

```javascript
window.BIOTECH_CONFIG = {
    apiBase: "https://sua-api.onrender.com/api"
};
```

Alternativa local ignorada pelo Git: copie `config.example.js` para `config.local.js` e carregue-o no HTML em vez de `config.js` (exige alterar as páginas).

### Servidor estático manual

```bash
npx --yes serve .
```

## 2. Backend (API)

### Build

```bash
cd api-backend
mvn -B clean package -DskipTests
java -jar target/biotech-api-1.0.0.jar
```

### Variáveis / perfil produção

1. Copie `src/main/resources/application.properties.example` para configuração do ambiente.
2. Use variáveis de ambiente ou `application-prod.properties` (não versionado) com:
   - `SPRING_DATASOURCE_URL` (PostgreSQL, etc.)
   - `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD`
3. **Desative** o console H2:

   ```properties
   spring.h2.console.enabled=false
   ```

### Plataformas sugeridas

| Plataforma   | Observação |
|-------------|------------|
| [Render](https://render.com) | Web Service, Java, comando `java -jar ...` |
| [Railway](https://railway.app) | Idem |
| [Fly.io](https://fly.io) | Dockerfile opcional |

Após o deploy, teste:

```bash
curl https://sua-api.exemplo.com/api/health
```

### CORS

`CorsConfig` permite qualquer origem (`*`) — útil em demo/acadêmico. Em produção real, restrinja a origem do GitHub Pages:

```java
.allowedOriginPatterns("https://brunocirqueira.github.io")
```

## 3. Checklist antes de apresentar

- [ ] `config.js` com `apiBase` da API publicada
- [ ] API respondendo em `/api/health`
- [ ] Console H2 desligado em produção
- [ ] Nenhum arquivo em `api-backend/target/` no Git
- [ ] CI verde no GitHub Actions

## 4. Limitações atuais

- Autenticação usa header `X-User-Email` (sem JWT) — adequado ao escopo do projeto, não para ambiente público sensível.
- Senhas são armazenadas conforme implementação em `UsuarioService` (verifique hash antes de deploy público prolongado).
