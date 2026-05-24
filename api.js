/**
 * Cliente HTTP para a API Bio-Tech (Spring Boot).
 * URL definida em config.js (window.BIOTECH_CONFIG.apiBase).
 */
const API_BASE =
    (typeof window !== "undefined" && window.BIOTECH_CONFIG && window.BIOTECH_CONFIG.apiBase) ||
    "http://localhost:8080/api";
var sessionKey = "biotech_session_email";

async function apiRequest(path, options = {}) {
    const headers = {
        "Content-Type": "application/json",
        ...(options.headers || {})
    };

    if (options.auth !== false) {
        const email = (localStorage.getItem(sessionKey) || "").trim().toLowerCase();
        if (email) headers["X-User-Email"] = email;
    }

    let response;
    try {
        response = await fetch(`${API_BASE}${path}`, {
            ...options,
            headers
        });
    } catch {
        throw new Error("Não foi possível conectar ao backend. Ele está rodando em http://localhost:8080 ?");
    }

    if (response.status === 204) return null;

    let body = null;
    const text = await response.text();
    if (text) {
        try {
            body = JSON.parse(text);
        } catch {
            body = { detail: text };
        }
    }

    if (!response.ok) {
        let msg = body?.detail || body?.title || `Erro ${response.status}`;
        if (response.status === 404 && path.includes("/medicoes")) {
            msg = body?.detail || "Recurso não encontrado. Verifique se você está logado e se o e-mail da sessão existe no banco.";
        }
        throw new Error(msg);
    }

    return body;
}

const BioTechApi = {
    cadastrar(dados) {
        return apiRequest("/auth/cadastro", {
            method: "POST",
            auth: false,
            body: JSON.stringify(dados)
        });
    },

    login(email, senha) {
        return apiRequest("/auth/login", {
            method: "POST",
            auth: false,
            body: JSON.stringify({ email, senha })
        });
    },

    redefinirSenha(email, senha) {
        return apiRequest("/auth/redefinir-senha", {
            method: "PUT",
            auth: false,
            body: JSON.stringify({ email, senha })
        });
    },

    obterPerfil() {
        return apiRequest("/usuarios/me");
    },

    atualizarPerfil(nome) {
        return apiRequest("/usuarios/perfil", {
            method: "PUT",
            body: JSON.stringify({ nome })
        });
    },

    listarMedicoes() {
        return apiRequest("/medicoes");
    },

    criarMedicao(dados) {
        return apiRequest("/medicoes", {
            method: "POST",
            body: JSON.stringify(dados)
        });
    },

    removerMedicao(id) {
        return apiRequest(`/medicoes/${id}`, { method: "DELETE" });
    },

    limparMedicoes() {
        return apiRequest("/medicoes", { method: "DELETE" });
    }
};
