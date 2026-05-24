// --- LÓGICA DE DADOS E MÉTODOS (API Spring Boot) ---
// sessionKey e BioTechApi vêm de api.js

let cachedUser = null;
let cachedHistory = [];

async function getLoggedUser() {
    const email = (localStorage.getItem(sessionKey) || "").trim().toLowerCase();
    if (!email) return null;

    if (cachedUser && (cachedUser.email || "").toLowerCase() === email) {
        return cachedUser;
    }

    try {
        const u = await BioTechApi.obterPerfil();
        cachedUser = {
            id: u.id,
            name: u.nome,
            email: u.email,
            phone: u.telefone,
            birthdate: u.dataNascimento
        };
        return cachedUser;
    } catch {
        return null;
    }
}

function normalizarMedicao(m) {
    if (!m) return null;
    return {
        id: m.id,
        date: m.date,
        weight: Number(m.weight),
        age: Number(m.age),
        sex: m.sex,
        bmi: Number(m.bmi),
        bodyFatPct: Number(m.bodyFatPct),
        fatKg: Number(m.fatKg),
        leanKg: Number(m.leanKg),
        waterPct: Number(m.waterPct),
        waterL: Number(m.waterL),
        tmb: Number(m.tmb)
    };
}

async function loadMeasurements() {
    try {
        const lista = await BioTechApi.listarMedicoes();
        cachedHistory = Array.isArray(lista) ? lista.map(normalizarMedicao).filter(Boolean) : [];
    } catch (err) {
        cachedHistory = [];
        console.error("Erro ao carregar medições:", err);
    }
    return cachedHistory;
}

// --- CONTROLE DA INTERFACE ---
var charts = { pizza: null };

function renderCharts(last) {
    if (typeof Chart === "undefined") return;
    if (charts.pizza) charts.pizza.destroy();
    const pizzaEl = document.getElementById("chartPizza");
    if (!pizzaEl) return;

    const dataValues = last
        ? [last.leanKg, last.fatKg, last.waterL].map((v) => Math.max(0, Number(v) || 0))
        : [1, 1, 1];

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

    requestAnimationFrame(() => charts.pizza?.resize());
}

if (typeof Chart !== "undefined") {
    Chart.register({
        id: "biotechDonutCenter",
        afterDraw: (chart) => {
            const cfg = chart.options.plugins.biotechDonutCenter;
            if (!cfg || !cfg.display) return;
            const { ctx, chartArea: { top, bottom, left, right } } = chart;
            ctx.save();
            const cx = (left + right) / 2, cy = (top + bottom) / 2;
            ctx.textAlign = "center";
            ctx.textBaseline = "middle";
            ctx.font = "900 30px sans-serif";
            ctx.fillStyle = "#1e293b";
            ctx.fillText(cfg.line1, cx, cy - 5);
            ctx.font = "700 14px sans-serif";
            ctx.fillStyle = "#64748b";
            ctx.fillText(cfg.line2, cx, cy + 20);
            ctx.restore();
        }
    });
}

const EXPLAIN_EMPTY =
    "Faça uma avaliação para ver o passo a passo com seus números.";

function alturaMetrosDaMedicao(m) {
    if (!m?.weight || !m?.bmi || m.bmi <= 0) return null;
    return Math.sqrt(m.weight / m.bmi);
}

function renderExplicacoesMedidas(last) {
    const set = (id, html) => {
        const el = document.getElementById(id);
        if (el) el.innerHTML = html;
    };

    if (!last) {
        set("explain-imc-calc", EXPLAIN_EMPTY);
        set("explain-gordura-calc", EXPLAIN_EMPTY);
        set("explain-magra-calc", EXPLAIN_EMPTY);
        set("explain-tmb-calc", EXPLAIN_EMPTY);
        set("explain-agua-calc", EXPLAIN_EMPTY);
        return;
    }

    const peso = last.weight;
    const alturaM = alturaMetrosDaMedicao(last);
    const alturaCm = alturaM ? alturaM * 100 : null;
    const idade = last.age;
    const sexoCod = last.sex === "M" ? 1 : 0;
    const sexoLabel = last.sex === "M" ? "masculino" : "feminino";
    const ajusteTmb = last.sex === "M" ? 5 : -161;
    const imc = last.bmi;
    const gorduraPct = last.bodyFatPct;
    const gorduraKg = last.fatKg;
    const magraKg = last.leanKg;
    const aguaL = last.waterL;
    const aguaPct = last.waterPct;
    const tmb = last.tmb;

    if (alturaM && alturaCm) {
        const altStr = alturaM.toFixed(2);
        set(
            "explain-imc-calc",
            `Com seus dados: ${peso} ÷ (${altStr})² = ${peso} ÷ ${(alturaM * alturaM).toFixed(4)} = <strong>${imc.toFixed(1)}</strong>`
        );

        const ajusteStr = ajusteTmb >= 0 ? `+ ${ajusteTmb}` : `− ${Math.abs(ajusteTmb)}`;
        set(
            "explain-tmb-calc",
            `Com seus dados: (10 × ${peso}) + (6,25 × ${alturaCm.toFixed(0)}) − (5 × ${idade}) ${ajusteStr} = <strong>${Math.round(tmb)} kcal/dia</strong> (${sexoLabel})`
        );
    } else {
        set("explain-imc-calc", `Resultado salvo: <strong>${imc.toFixed(1)}</strong>`);
        set("explain-tmb-calc", `Resultado salvo: <strong>${Math.round(tmb)} kcal/dia</strong>`);
    }

    const deurenberg =
        (1.2 * imc) + (0.23 * idade) - (10.8 * sexoCod) - 5.4;
    set(
        "explain-gordura-calc",
        `Com seus dados: (1,20 × ${imc.toFixed(1)}) + (0,23 × ${idade}) − (10,8 × ${sexoCod}) − 5,4 = ${deurenberg.toFixed(2)}% → <strong>${gorduraPct.toFixed(1)}%</strong> (${sexoLabel})`
    );

    set(
        "explain-magra-calc",
        `Massa gorda: ${peso} × (${gorduraPct.toFixed(1)} ÷ 100) = <strong>${gorduraKg.toFixed(1)} kg</strong>. Massa magra: ${peso} − ${gorduraKg.toFixed(1)} = <strong>${magraKg.toFixed(1)} kg</strong>`
    );

    set(
        "explain-agua-calc",
        `Água: ${magraKg.toFixed(1)} × 0,732 = <strong>${aguaL.toFixed(1)} L</strong>. Percentual: (${aguaL.toFixed(1)} ÷ ${peso}) × 100 = <strong>${aguaPct.toFixed(1)}%</strong>`
    );
}

function atualizarInterface() {
    const history = cachedHistory;
    const last = history[0] || null;

    if (last) {
        document.getElementById("c-tmb").textContent = Math.round(last.tmb);
        document.getElementById("c-gordura").textContent = last.bodyFatPct.toFixed(1);
        document.getElementById("c-magra").textContent = last.leanKg.toFixed(1);
        document.getElementById("c-imc").textContent = last.bmi.toFixed(1);
        document.getElementById("c-agua").textContent = last.waterPct.toFixed(1);
    } else {
        ["c-tmb", "c-gordura", "c-magra", "c-imc", "c-agua"].forEach((id) => {
            const el = document.getElementById(id);
            if (el) el.textContent = "--";
        });
    }

    renderExplicacoesMedidas(last);

    const tbody = document.getElementById('histBody');
    tbody.innerHTML = history.map((item) => `
        <tr>
            <td>${item.date}</td><td>${item.weight}</td><td>${item.age}</td><td>${item.sex}</td>
            <td>${Math.round(item.tmb)}</td><td>${item.bodyFatPct.toFixed(1)}</td><td>${item.leanKg.toFixed(1)}</td>
            <td>${item.bmi.toFixed(1)}</td><td>${item.waterPct.toFixed(1)}</td>
            <td><button onclick="removerItem(${item.id})" class="btn-link-del">Excluir</button></td>
        </tr>
    `).join('');

    renderCharts(last);
}

async function processarDados() {
    const peso = parseFloat(document.getElementById('in_peso').value);
    const alturaM = parseFloat(document.getElementById('in_altura').value);
    const idade = parseInt(document.getElementById('in_idade').value);
    const sexo = document.getElementById('in_sexo').value;

    if (!peso || !alturaM || !idade) {
        alert("Preencha todos os campos!");
        return;
    }

    const btn = document.getElementById("btnCalcular");
    if (btn) btn.disabled = true;

    try {
        const nova = normalizarMedicao(await BioTechApi.criarMedicao({
            pesoKg: peso,
            alturaCm: alturaM * 100,
            idade: idade,
            sexo: sexo
        }));

        if (!nova) throw new Error("Resposta inválida do servidor.");

        cachedHistory = [nova, ...cachedHistory.filter((m) => m.id !== nova.id)];
        atualizarInterface();

        document.getElementById("in_peso").value = "";
        document.getElementById("in_altura").value = "";
        document.getElementById("in_idade").value = "";
    } catch (err) {
        alert(err.message || "Não foi possível salvar. O backend está rodando?");
    } finally {
        if (btn) btn.disabled = false;
    }
}

function setupNavigation() {
    const mainNav = document.getElementById("mainNav");
    if (!mainNav) return;

    mainNav.addEventListener("click", (e) => {
        if (e.target.tagName !== "A") return;
        const view = e.target.getAttribute("data-view");
        document.querySelectorAll(".view").forEach((v) => v.classList.remove("is-active"));
        document.querySelectorAll("#mainNav a").forEach((a) => a.classList.remove("active"));
        document.getElementById(`view-${view}`)?.classList.add("is-active");
        e.target.classList.add("active");
    });
}

function setupButtons() {
    document.getElementById("btnCalcular")?.addEventListener("click", () => processarDados());

    const btnPrint = document.getElementById("btnPrint");
    if (btnPrint) {
        btnPrint.addEventListener("click", async (e) => {
            const ok = await buildPrintView();
            if (!ok) {
                e.preventDefault();
                return;
            }
            window.print();
        });
    }

    window.addEventListener("beforeprint", () => {
        buildPrintView().catch(() => {});
    });
}

async function initApp() {
    if (typeof BioTechApi === "undefined") {
        alert("Erro ao carregar api.js. Recarregue a página.");
        return;
    }

    const user = await getLoggedUser();
    if (!user) {
        window.location.href = "login.html";
        return;
    }

    document.getElementById("sidebarUser").textContent = user.name || "";
    document.getElementById("pfNome").value = user.name || "";
    document.getElementById("pfEmail").value = user.email || "";

    await loadMeasurements();
    atualizarInterface();
}

document.addEventListener("DOMContentLoaded", () => {
    setupNavigation();
    setupButtons();
    initApp();
});

// Compatibilidade com onclick no HTML
window.processarDados = processarDados;
window.salvarPerfil = salvarPerfil;
window.logout = logout;
window.removerItem = removerItem;
window.limparHistorico = limparHistorico;

async function salvarPerfil(e) {
    if (e && typeof e.preventDefault === "function") e.preventDefault();

    const user = await getLoggedUser();
    if (!user) {
        window.location.href = "login.html";
        return;
    }

    const nome = (document.getElementById("pfNome").value || "").trim();
    if (!nome) return alert("Informe seu nome.");

    try {
        const atualizado = await BioTechApi.atualizarPerfil(nome);
        cachedUser = {
            ...cachedUser,
            name: atualizado.nome,
            email: atualizado.email
        };
        document.getElementById("sidebarUser").textContent = atualizado.nome;
        alert("Perfil atualizado.");
    } catch (err) {
        alert(err.message || "Erro ao salvar perfil.");
    }
}

function logout() {
    localStorage.removeItem(sessionKey);
    localStorage.removeItem("loggedUser");
    cachedUser = null;
    cachedHistory = [];
    window.location.href = "login.html";
}

async function removerItem(id) {
    try {
        await BioTechApi.removerMedicao(id);
        await loadMeasurements();
        atualizarInterface();
    } catch (err) {
        alert(err.message || "Erro ao excluir.");
    }
}

async function limparHistorico() {
    if (!confirm("Deseja apagar todo o histórico?")) return;
    try {
        await BioTechApi.limparMedicoes();
        cachedHistory = [];
        atualizarInterface();
    } catch (err) {
        alert(err.message || "Erro ao limpar histórico.");
    }
}

function formatDateFromPtBrDateTime(s) {
    if (!s) return "--";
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
    const p = Number(pct);
    if (!Number.isFinite(p)) return "--";

    const s = sex === "F" ? "F" : "M";
    const normal = s === "M" ? [10, 20] : [18, 28];

    if (p < normal[0]) return "seu nível de gordura corporal está abaixo do normal.";
    if (p <= normal[1]) return "seu nível de gordura corporal está dentro do normal.";
    return "seu nível de gordura corporal está elevado.";
}

async function buildPrintView() {
    const user = await getLoggedUser();
    if (!user) return false;

    const history = cachedHistory;
    const last = history[0] || null;
    if (!last) {
        alert("Você ainda não tem resultados para imprimir. Faça uma avaliação primeiro.");
        return false;
    }

    const el = (id) => document.getElementById(id);
    const set = (id, value) => { const n = el(id); if (n) n.textContent = value ?? "--"; };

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

    const bioId = String(user.id || user.email || "00000").replace(/\W/g, "").slice(-5).padStart(5, "0");
    set("prBioId", bioId);

    set("prGordura", Number(last.bodyFatPct).toFixed(1));
    set("prImc", Number(last.bmi).toFixed(1));
    set("prTmb", String(Math.round(last.tmb)));
    set("prMagra", Number(last.leanKg).toFixed(1));
    set("prAgua", Number(last.waterPct).toFixed(1));

    const resultado = "Resultado: " + bodyFatClassification(last.sex, last.bodyFatPct);
    set("prResultado", resultado);

    return true;
}
