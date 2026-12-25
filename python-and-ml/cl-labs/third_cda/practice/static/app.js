const state = {
  lang: "ru",
  which: 1,
  mode: "lemma",
  tab: "task1",
  summary: {},
  examples: {},
  textsPrepared: {},
};

const $ = (s) => document.querySelector(s);
const statusEl = $("#status");
const toastEl  = $("#toast");

function setStatus(m) { statusEl.textContent = m; }

function toast(m) {
  toastEl.textContent = m;
  toastEl.classList.add("show");
  clearTimeout(toast._t);
  toast._t = setTimeout(() => toastEl.classList.remove("show"), 2200);
}

async function api(path, opts = {}) {
  const res = await fetch(path, {
    headers: { "Content-Type": "application/json" },
    ...opts,
  });
  if (!res.ok) {
    const e = await res.json().catch(() => ({}));
    throw new Error(e.error || res.statusText);
  }
  return res.json();
}

function fmt(n) {
  return typeof n === "number" ? n.toLocaleString("ru-RU") : (n ?? "—");
}

function escapeHtml(s) {
  return String(s).replace(/[&<>"']/g, c => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  }[c]));
}

/* ---------- модалки ---------- */
function openModal(id) { $(id).classList.add("open"); }
function closeModal(el) { el.closest(".modal").classList.remove("open"); }
document.querySelectorAll("[data-close]").forEach(btn =>
  btn.addEventListener("click", () => closeModal(btn))
);
document.querySelectorAll(".modal").forEach(m =>
  m.addEventListener("click", e => { if (e.target === m) m.classList.remove("open"); })
);
document.addEventListener("keydown", e => {
  if (e.key === "Escape")
    document.querySelectorAll(".modal.open").forEach(m => m.classList.remove("open"));
});

/* ---------- шаги ---------- */
function updateSteps() {
  $("#chk-lang").classList.add("done");
  $("#chk-lang-text").textContent = `${state.lang.toUpperCase()} выбран`;
  $("#step-1").classList.add("done");

  const textsDone = !!state.textsPrepared[state.lang];
  $("#chk-texts").classList.toggle("done", textsDone);
  $("#chk-texts-text").textContent = textsDone
    ? "Тексты готовы"
    : "Тексты ещё не подготовлены";
  $("#step-2").classList.toggle("done", textsDone);

  const modelsDone = !!state.summary[state.lang];
  $("#chk-models").classList.toggle("done", modelsDone);
  $("#chk-models-text").textContent = modelsDone
    ? "Модели посчитаны"
    : "Модели ещё не посчитаны";
  $("#step-3").classList.toggle("done", modelsDone);

  const current = !textsDone ? "step-2" : !modelsDone ? "step-3" : null;
  ["step-1", "step-2", "step-3"].forEach(id =>
    $("#" + id).classList.remove("current")
  );
  if (current) $("#" + current).classList.add("current");

  $("#tab-task4").disabled = state.lang !== "en";
  if (state.lang !== "en" && state.tab === "task4") state.tab = "task1";
  document.querySelectorAll("#tabs button").forEach(b =>
    b.classList.toggle("active", b.dataset.tab === state.tab)
  );
}

/* ---------- карточки ---------- */
function card(label, value, hint, wide = false) {
  return `
    <div class="result-card ${wide ? "wide" : ""}">
      <div class="label">${escapeHtml(label)}</div>
      <div class="value">${value}</div>
      ${hint ? `<div class="hint">${escapeHtml(hint)}</div>` : ""}
    </div>`;
}
function section(title) {
  return `<div class="section-title">${escapeHtml(title)}</div>`;
}
function wideTable(headers, rows) {
  const th = headers.map((h, i) =>
    `<th class="${i === 0 ? "" : "num"}">${escapeHtml(h)}</th>`
  ).join("");
  const tr = rows.map(r =>
    `<tr>${r.map((c, i) =>
      `<td class="${i === 0 ? "" : "num"}">${c}</td>`
    ).join("")}</tr>`
  ).join("");
  return `
    <div class="result-card wide">
      <table class="tokens-table">
        <thead><tr>${th}</tr></thead>
        <tbody>${tr}</tbody>
      </table>
    </div>`;
}

function renderTab() {
  const d = state.summary[state.lang];
  const box = $("#tab-content");
  $("#page-info").textContent = d ? `язык ${state.lang.toUpperCase()}` : "—";
  $("#results-title").textContent = d
    ? `Результаты — ${state.lang.toUpperCase()}`
    : "Результаты";

  if (state.tab !== "examples" && !d) {
    box.innerHTML = `
      <div class="empty-tab">
        Сначала посчитайте модели: кнопка <b>«Посчитать модели»</b> слева.<br>
        После этого здесь появятся результаты по выбранному заданию.
      </div>`;
    return;
  }

  if (state.tab === "task1") {
    const t = d.task1;
    box.innerHTML = `
      ${section("Тексты")}
      ${card("Токенов в тексте 1", fmt(t.tokens1), "после нормализации и стоп-слов")}
      ${card("Токенов в тексте 2", fmt(t.tokens2), "после нормализации и стоп-слов")}
      ${card("Уникальных в тексте 1", fmt(t.unique1), "размер словаря T1")}
      ${card("Уникальных в тексте 2", fmt(t.unique2), "размер словаря T2")}
      ${card("Объединённый словарь", fmt(t.vocab), "уникальные слова двух текстов")}

      ${section("One-hot: пересечение мультимножеств")}
      ${card("|A| — T1", fmt(t.multiset1), "сумма частот всех слов T1")}
      ${card("|B| — T2", fmt(t.multiset2), "сумма частот всех слов T2")}
      ${card("|A ∩ B|", fmt(t.intersection_multiset), "общие вхождения с кратностью")}
      ${card("Jaccard", t.jaccard_multiset, "|A∩B| / (|A|+|B|−|A∩B|)")}

      ${section("Косинусы")}
      ${card("One-hot cosine", t.onehot_cosine, "по бинарным векторам")}
      ${card("TF cosine", t.tf_cosine, "по частотам — основной результат")}
    `;
  } else if (state.tab === "task2") {
    const t = d.task2;
    box.innerHTML = `
      ${section("Биграммы (пары слов)")}
      ${card("Биграмм в T1", fmt(t.bigrams1), "пар (w_i, w_{i+1})")}
      ${card("Биграмм в T2", fmt(t.bigrams2), "пар (w_i, w_{i+1})")}
      ${card("Словарь биграмм", fmt(t.vocab_bigrams), "уникальные пары")}
      ${card("TF cosine (биграммы)", t.tf_cosine, "ниже, чем у униграмм, из-за разреженности")}
    `;
  } else if (state.tab === "task3") {
    const t = d.task3;
    box.innerHTML = `
      ${section("TF-IDF")}
      ${card("Словарь TF-IDF", fmt(t.vocab), "те же уникальные слова")}
      ${card("TF-IDF cosine", t.tfidf_cosine, "косинус между TF-IDF векторами")}
      ${card("Ограничение", "N = 2", "IDF принимает только 2 значения — обсудить в отчёте", true)}
    `;
  } else if (state.tab === "task4") {
    const t = d.task4;
    if (!t) {
      box.innerHTML = `<div class="empty-tab">Стемминг доступен только для <b>EN</b>.</div>`;
      return;
    }
    const delta = (t.tfidf_stem - t.tfidf_lemma).toFixed(4);
    box.innerHTML = `
      ${section("Сравнение нормализации в TF-IDF (EN)")}
      ${card("TF-IDF cosine (lemma)", t.tfidf_lemma, "с лемматизацией (simplemma)")}
      ${card("TF-IDF cosine (stem)", t.tfidf_stem, "со стеммингом (SnowballStemmer)")}
      ${card("Δ (stem − lemma)", delta, "если < 0 — стемминг даёт меньшее сходство")}
      ${card("Словарь (lemma)", fmt(t.lemma_vocab), "уникальных лемм")}
      ${card("Словарь (stem)", fmt(t.stem_vocab), "уникальных стемов")}
    `;
  } else if (state.tab === "examples") {
    renderExamples(box);
  }
}

function renderExamples(box) {
  const ex = state.examples[state.lang];
  if (!ex) {
    box.innerHTML = `
      <div class="empty-tab">
        Сначала посчитайте модели: кнопка <b>«Посчитать модели»</b> слева.<br>
        После этого здесь появятся показательные примеры.
      </div>`;
    return;
  }

  const commonRows = ex.top_common_words.map(r =>
    [escapeHtml(r.word), fmt(r.t1), fmt(r.t2), fmt(r.min)]
  );

  const onlyT1Rows = ex.top_only_in_t1.map(r =>
    [escapeHtml(r.word), fmt(r.count)]
  );
  const onlyT2Rows = ex.top_only_in_t2.map(r =>
    [escapeHtml(r.word), fmt(r.count)]
  );

  const bgRows = ex.top_common_bigrams.map(r =>
    [escapeHtml(r.bigram), fmt(r.t1), fmt(r.t2), fmt(r.min)]
  );

  const msRows = ex.multiset_example.rows.map(r =>
    [escapeHtml(r.word), fmt(r.t1), fmt(r.t2), fmt(r.min)]
  );

  const ohTfRows = ex.onehot_vs_tf_example.map(r =>
    [escapeHtml(r.word), r.oh1, r.oh2, r.tf1.toFixed(6), r.tf2.toFixed(6)]
  );

  let stemBlock = "";
  if (ex.stem_examples && ex.stem_examples.length) {
    const rows = ex.stem_examples.map(r =>
      [escapeHtml(r.form), escapeHtml(r.lemma), escapeHtml(r.stem)]
    );
    stemBlock = `
      ${section("Задание 4 — примеры нормализации (EN)")}
      ${wideTable(["словоформа", "lemma", "stem"], rows)}
      <div class="result-card wide">
        <div class="hint">
          Лемматизация даёт словарную форму (<code>better → good</code>),
          стемминг — грубую основу (<code>better → better</code>), но склеивает
          больше словоформ (<code>studies/studied → studi</code>).
        </div>
      </div>`;
  }

  box.innerHTML = `
    ${section("Топ-20 общих слов (по min(c1, c2))")}
    ${wideTable(["слово", "T1", "T2", "min"], commonRows)}

    ${section("Пересечение мультимножеств — пример")}
    ${wideTable(["слово", "c1 (T1)", "c2 (T2)", "min"], msRows)}
    <div class="result-card wide">
      <div class="hint">
        Сумма min по этим 5 словам = <b>${fmt(ex.multiset_example.sum_min)}</b>.
        Полное пересечение |A∩B| — во вкладке «Задание 1».
      </div>
    </div>

    ${section("One-hot vs TF — одни и те же слова")}
    ${wideTable(["слово", "OH T1", "OH T2", "TF T1", "TF T2"], ohTfRows)}
    <div class="result-card wide">
      <div class="hint">
        One-hot различает только «есть/нет», поэтому у общих слов вектор
        одинаковый. TF учитывает частоту — отсюда разница весов и более
        высокий TF-косинус.
      </div>
    </div>

    ${section("Топ-10 общих биграмм")}
    ${wideTable(["биграмма", "T1", "T2", "min"], bgRows)}

    ${section("Уникальные слова (есть только в одном тексте)")}
    <div class="result-card">
      <div class="label">Только в T1 (топ-10)</div>
      <table class="tokens-table"><tbody>
        ${onlyT1Rows.map(r => `<tr><td>${r[0]}</td><td class="num">${r[1]}</td></tr>`).join("")}
      </tbody></table>
    </div>
    <div class="result-card">
      <div class="label">Только в T2 (топ-10)</div>
      <table class="tokens-table"><tbody>
        ${onlyT2Rows.map(r => `<tr><td>${r[0]}</td><td class="num">${r[1]}</td></tr>`).join("")}
      </tbody></table>
    </div>

    ${stemBlock}
  `;
}

/* ---------- данные ---------- */
async function loadSummary() {
  try {
    setStatus("Загрузка метрик...");
    const data = await api("/api/summary");
    state.summary = data.langs || {};
    updateSteps();
    renderTab();
    renderSidebar();
    setStatus("Готово");
  } catch (e) {
    toast("Ошибка загрузки: " + e.message);
    setStatus("Ошибка");
  }
}

async function loadExamples() {
  try {
    const data = await api("/api/examples");
    state.examples = data.langs || {};
  } catch (e) {
    state.examples = {};
  }
}

function renderSidebar() {
  const d = state.summary[state.lang];
  ["toks1","toks2","uniq1","uniq2","vocab-uni"].forEach(id =>
    $("#" + id).textContent = "—"
  );
  if (!d) return;
  $("#toks1").textContent = fmt(d.task1.tokens1);
  $("#toks2").textContent = fmt(d.task1.tokens2);
  $("#uniq1").textContent = fmt(d.task1.unique1);
  $("#uniq2").textContent = fmt(d.task1.unique2);
  $("#vocab-uni").textContent = fmt(d.task1.vocab);
}

/* ---------- токены в модалке ---------- */
async function peekTokens() {
  const { lang, which, mode } = state;
  if (mode === "stem" && lang !== "en") {
    return toast("Стемминг доступен только для EN");
  }
  try {
    setStatus(`Загрузка токенов (${mode}, текст ${which})...`);
    const data = await api(`/api/${lang}/tokens/${which}?mode=${mode}&limit=200`);
    const tbody = $("#tokens-body");
    tbody.innerHTML = "";
    if (!data.items.length) {
      tbody.innerHTML = `<tr><td colspan="2" class="empty">Пусто</td></tr>`;
    } else {
      data.items.forEach((t, i) => {
        const tr = document.createElement("tr");
        tr.innerHTML = `<td class="num">${i + 1}</td><td>${escapeHtml(t)}</td>`;
        tbody.appendChild(tr);
      });
    }
    $("#tokens-title").textContent =
      `Токены (${mode}, текст ${which}) — всего ${fmt(data.total)}, уникальных ${fmt(data.unique)}`;
    openModal("#modal-tokens");
    setStatus("Готово");
  } catch (e) {
    toast("Ошибка: " + e.message);
  }
}

/* ---------- обработчики ---------- */
$("#lang-select").addEventListener("change", e => {
  state.lang = e.target.value;
  updateSteps();
  renderTab();
  renderSidebar();
});

$("#tabs").addEventListener("click", e => {
  const btn = e.target.closest("button[data-tab]");
  if (!btn || btn.disabled) return;
  state.tab = btn.dataset.tab;
  document.querySelectorAll("#tabs button").forEach(b =>
    b.classList.toggle("active", b === btn)
  );
  renderTab();
});

$("#which-seg").addEventListener("click", e => {
  const btn = e.target.closest("button");
  if (!btn) return;
  document.querySelectorAll("#which-seg button").forEach(b => b.classList.remove("active"));
  btn.classList.add("active");
  state.which = +btn.dataset.which;
});

$("#mode-seg").addEventListener("click", e => {
  const btn = e.target.closest("button");
  if (!btn) return;
  if (btn.dataset.mode === "stem" && state.lang !== "en") {
    return toast("Стемминг доступен только для EN");
  }
  document.querySelectorAll("#mode-seg button").forEach(b => b.classList.remove("active"));
  btn.classList.add("active");
  state.mode = btn.dataset.mode;
});

$("#peek-btn").addEventListener("click", peekTokens);
$("#peek-refresh").addEventListener("click", peekTokens);

$("#prepare-btn").addEventListener("click", async () => {
  try {
    const r = await api(`/api/prepare/${state.lang}`, { method: "POST" });
    state.textsPrepared[state.lang] = true;
    $("#tx1").textContent = `${r.text1.chars.toLocaleString("ru-RU")} симв.`;
    $("#tx2").textContent = `${r.text2.chars.toLocaleString("ru-RU")} симв.`;
    updateSteps();
    toast(`Тексты готовы (${state.lang.toUpperCase()})`);
  } catch (e) {
    toast("Ошибка: " + e.message);
  }
});

$("#build-btn").addEventListener("click", async () => {
  setStatus("Пересчёт моделей...");
  try {
    const r = await api(`/api/build/${state.lang}`, { method: "POST" });
    state.summary[state.lang] = r.data;
    await loadExamples();
    updateSteps();
    renderTab();
    renderSidebar();
    toast("Готово");
  } catch (e) {
    toast("Ошибка: " + e.message);
    setStatus("Ошибка");
  }
});

$("#build-all-btn").addEventListener("click", async () => {
  const ok = confirm("Пересчитать модели для RU и EN?");
  if (!ok) return;
  setStatus("Пересчёт всех моделей...");
  try {
    await api("/api/build", { method: "POST" });
    await loadSummary();
    await loadExamples();
    renderTab();
    toast("Все модели пересчитаны");
  } catch (e) {
    toast("Ошибка: " + e.message);
  }
});

$("#open-summary-btn").addEventListener("click", async () => {
  try {
    const data = await api("/api/summary");
    $("#summary-json").textContent = JSON.stringify(data, null, 2);
    openModal("#modal-summary");
  } catch (e) {
    toast("Ошибка: " + e.message);
  }
});

(async () => {
  await loadSummary();
  await loadExamples();
  renderTab();
})();