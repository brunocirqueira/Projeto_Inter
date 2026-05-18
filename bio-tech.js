// --- LÓGICA DE DADOS E MÉTODOS ---
const storageKey = "biotech_data";

const sessionKey = "biotech_session_email";
const usersKey = "biotech_users";

function readUsers() {
    try {
        return JSON.parse(localStorage.getItem(usersKey) || "[]");
    } catch {
        return [];
    }
}

function writeUsers(users) {
    localStorage.setItem(usersKey, JSON.stringify(users || []));
}

function getLoggedUser() {
    const email = (localStorage.getItem(sessionKey) || "").trim().toLowerCase();
    if (!email) return null;

    const users = readUsers();
    const found = users.find(u => (u.email || "").trim().toLowerCase() === email);
    return found || { email, name: email.split("@")[0] || "Usuário" };
}

function readMeasurements(email) {
    const all = JSON.parse(localStorage.getItem(storageKey)) || {};
    return all[email] || [];
}

function writeMeasurements(email, data) {
    const all = JSON.parse(localStorage.getItem(storageKey)) || {};
    all[email] = data;
    localStorage.setItem(storageKey, JSON.stringify(all));
}

function calcResults(d) {
    const bmi = d.weightKg / ((d.heightCm / 100) ** 2);
    // Estimativa simplificada baseada em fórmulas comuns de bioimpedância
    const bodyFatPct = (d.sex === 'M') ? (1.20 * bmi) + (0.23 * d.age) - 16.2 : (1.20 * bmi) + (0.23 * d.age) - 5.4;
    const fatKg = d.weightKg * (bodyFatPct / 100);
    const leanKg = d.weightKg - fatKg;
    const waterPct = (d.sex === 'M') ? 60 : 55; // Média simplificada
    const tmb = 370 + (21.6 * leanKg);
    
    return {
        date: new Date().toLocaleString('pt-BR'),
        weight: d.weightKg,
        age: d.age,
        sex: d.sex,
        bmi: bmi,
        bodyFatPct: bodyFatPct,
        fatKg: fatKg,
        leanKg: leanKg,
        waterPct: waterPct,
        waterL: d.weightKg * (waterPct/100),
        tmb: tmb,
        visceralIndex: Math.floor(bodyFatPct / 4) // Estimativa visual do gráfico
    };
}

// --- CONTROLE DA INTERFACE ---
var charts = { pizza: null };

function renderCharts(last) {
    if (charts.pizza) charts.pizza.destroy();
    const pizzaEl = document.getElementById('chartPizza');
    if (!pizzaEl) return;

    const dataValues = last ? [last.leanKg, last.fatKg, last.waterL] : [1, 1, 1];
    
    charts.pizza = new Chart(pizzaEl, {
        type: 'doughnut',
        data: {
            labels: ['Massa Magra (kg)', 'Gordura (kg)', 'Água (L)'],
            datasets: [{
                data: dataValues,
                backgroundColor: ['#2dd4bf', '#a855f7', '#3b82f6'],
                borderWidth: 0
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            cutout: '75%',
            plugins: {
                legend: { position: 'bottom' },
                biotechDonutCenter: {
                    display: !!last,
                    line1: last ? last.bmi.toFixed(1) : '--',
                    line2: 'IMC'
                }
            }
        }
    });
}

// Registro do Plugin para o IMC no centro
Chart.register({
    id: 'biotechDonutCenter',
    afterDraw: (chart) => {
        const cfg = chart.options.plugins.biotechDonutCenter;
        if (!cfg || !cfg.display) return;
        const { ctx, chartArea: { top, bottom, left, right } } = chart;
        ctx.save();
        const cx = (left + right) / 2, cy = (top + bottom) / 2;
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.font = "900 30px sans-serif"; ctx.fillStyle = "#1e293b";
        ctx.fillText(cfg.line1, cx, cy - 5);
        ctx.font = "700 14px sans-serif"; ctx.fillStyle = "#64748b";
        ctx.fillText(cfg.line2, cx, cy + 20);
        ctx.restore();
    }
});

function atualizarInterface() {
    const user = getLoggedUser();
    const history = readMeasurements(user.email);
    const last = history[0] || null;

    if (last) {
        document.getElementById('c-tmb').textContent = Math.round(last.tmb);
        document.getElementById('c-gordura').textContent = last.bodyFatPct.toFixed(1);
        document.getElementById('c-magra').textContent = last.leanKg.toFixed(1);
        document.getElementById('c-imc').textContent = last.bmi.toFixed(1);
        document.getElementById('c-agua').textContent = last.waterPct.toFixed(1);
        document.getElementById('c-visc').textContent = last.visceralIndex;
    }

    // Renderiza Tabela
    const tbody = document.getElementById('histBody');
    tbody.innerHTML = history.map((item, idx) => `
        <tr>
            <td>${item.date}</td><td>${item.weight}</td><td>${item.age}</td><td>${item.sex}</td>
            <td>${Math.round(item.tmb)}</td><td>${item.bodyFatPct.toFixed(1)}</td><td>${item.leanKg.toFixed(1)}</td>
            <td>${item.bmi.toFixed(1)}</td><td>${item.waterPct}</td><td>${item.visceralIndex}</td>
            <td><button onclick="removerItem(${idx})" class="btn-link-del">Excluir</button></td>
        </tr>
    `).join('');

    renderCharts(last);
}

function processarDados() {
    const user = getLoggedUser();
    const d = {
        weightKg: parseFloat(document.getElementById('in_peso').value),
        heightCm: parseFloat(document.getElementById('in_altura').value) * 100,
        age: parseInt(document.getElementById('in_idade').value),
        sex: document.getElementById('in_sexo').value
    };

    if (!d.weightKg || !d.heightCm || !d.age) return alert("Preencha todos os campos!");

    const res = calcResults(d);
    const history = readMeasurements(user.email);
    history.unshift(res);
    writeMeasurements(user.email, history);
    atualizarInterface();
}

// --- NAVEGAÇÃO ---
document.getElementById('mainNav').addEventListener('click', (e) => {
    if (e.target.tagName === 'A') {
        const view = e.target.getAttribute('data-view');
        document.querySelectorAll('.view').forEach(v => v.classList.remove('is-active'));
        document.querySelectorAll('#mainNav a').forEach(a => a.classList.remove('active'));
        
        document.getElementById(`view-${view}`).classList.add('is-active');
        e.target.classList.add('active');
    }
});

window.onload = () => {
    const user = getLoggedUser();
    if (!user) {
        window.location.href = "login.html";
        return;
    }

    document.getElementById('sidebarUser').textContent = user.name || '';
    document.getElementById('pfNome').value = user.name || '';
    document.getElementById('pfEmail').value = user.email || '';
    atualizarInterface();
};

function salvarPerfil(e) {
    if (e && typeof e.preventDefault === "function") e.preventDefault();

    const user = getLoggedUser();
    if (!user) {
        window.location.href = "login.html";
        return;
    }

    const nome = (document.getElementById("pfNome").value || "").trim();
    if (!nome) return alert("Informe seu nome.");

    const users = readUsers();
    const idx = users.findIndex(u => (u.email || "").trim().toLowerCase() === (user.email || "").trim().toLowerCase());
    if (idx >= 0) {
        users[idx] = { ...users[idx], name: nome, lastVisitAt: new Date().toISOString() };
        writeUsers(users);
    }

    document.getElementById("sidebarUser").textContent = nome;
    alert("Perfil atualizado.");
}

function logout() {
    localStorage.removeItem(sessionKey);
    // compat: caso tenha sido usado em versões antigas
    localStorage.removeItem("loggedUser");
    window.location.href = "login.html";
}

function removerItem(index) {
    const user = getLoggedUser();
    let history = readMeasurements(user.email);
    history.splice(index, 1);
    writeMeasurements(user.email, history);
    atualizarInterface();
}

function limparHistorico() {
    if(confirm("Deseja apagar todo o histórico?")) {
        const user = getLoggedUser();
        writeMeasurements(user.email, []);
        atualizarInterface();
    }
}

function formatDateFromPtBrDateTime(s) {
    if (!s) return "--";
    // Entrada típica: "05/05/2026 11:44:10" (pt-BR). Queremos só a data.
    const parts = String(s).split(" ");
    return parts[0] || "--";
}

function calcAgeFromBirthdate(isoDate) {
    if (!isoDate) return null;
    const d = new Date(isoDate);
    if (Number.isNaN(d.getTime())) return null;
    const now = new Date();
    let age = now.getFullYear() - d.getFullYear();
    const m = now.getMonth() - d.getMonth();
    if (m < 0 || (m === 0 && now.getDate() < d.getDate())) age--;
    return age;
}

function bodyFatClassification(sex, pct) {
    // Faixas simples (adultos) só para texto do laudo
    const p = Number(pct);
    if (!Number.isFinite(p)) return "--";

    const s = sex === "F" ? "F" : "M";
    const normal = s === "M" ? [10, 20] : [18, 28];

    if (p < normal[0]) return "seu nível de gordura corporal está abaixo do normal.";
    if (p <= normal[1]) return "seu nível de gordura corporal está dentro do normal.";
    return "seu nível de gordura corporal está elevado.";
}

function buildPrintView() {
    const user = getLoggedUser();
    if (!user) return false;

    const history = readMeasurements(user.email);
    const last = history[0] || null;
    if (!last) {
        alert("Você ainda não tem resultados para imprimir. Faça uma avaliação primeiro.");
        return false;
    }

    const el = (id) => document.getElementById(id);
    const set = (id, value) => { const n = el(id); if (n) n.textContent = value ?? "--"; };

    // Dados do usuário (alguns podem não existir no cadastro atual -> imprime em branco)
    set("prNome", user.name || "--");
    set("prNasc", user.birthdate ? String(user.birthdate).split("-").reverse().join("/") : "--");
    set("prIdade", last.age ?? calcAgeFromBirthdate(user.birthdate) ?? "--");
    set("prSexo", last.sex === "F" ? "Feminino" : (last.sex === "M" ? "Masculino" : "--"));
    set("prCelular", user.phone || "--");
    set("prEmail", user.email || "--");
    set("prCpf", user.cpf || "--");
    set("prPcd", (typeof user.pcd === "boolean") ? (user.pcd ? "Sim" : "Não") : (user.pcd || "--"));
    set("prEndereco", user.address || "--");

    set("prDataExame", formatDateFromPtBrDateTime(last.date));

    // Um “ID” simples pro exame (não é clínico, só número para impressão)
    const bioId = String(user.id || user.email || "00000").replace(/\W/g, "").slice(-5).padStart(5, "0");
    set("prBioId", bioId);

    // Métricas
    set("prGordura", Number(last.bodyFatPct).toFixed(1));
    set("prImc", Number(last.bmi).toFixed(1));
    set("prVisceral", String(last.visceralIndex ?? "--"));
    set("prTmb", String(Math.round(last.tmb)));
    set("prMagra", Number(last.leanKg).toFixed(1));
    set("prAgua", Number(last.waterPct).toFixed(1));

    const resultado = "Resultado: " + bodyFatClassification(last.sex, last.bodyFatPct);
    set("prResultado", resultado);

    return true;
}

(function setupPrint() {
    const btn = document.getElementById("btnPrint");
    if (btn) {
        btn.addEventListener("click", (e) => {
            // Garante que o HTML de impressão esteja preenchido antes de imprimir
            const ok = buildPrintView();
            if (!ok) {
                e.preventDefault();
                return;
            }
            window.print();
        });
    }

    // Caso o usuário use Ctrl+P
    window.addEventListener("beforeprint", () => {
        try { buildPrintView(); } catch {}
    });
})();