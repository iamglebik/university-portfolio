const state = {
  tab: "prep",
  prep: null,
  summary: null,
  probeResult: null,
};

const $ = (s) => document.querySelector(s);
const statusEl = $("#status");
const toastEl  = $("#toast");

function setStatus(m) { statusEl.textContent = m; }

function toast(m) {
  toastEl.textContent = m;
  toastEl.classList.add("show");
  clearTimeout(toast._t);
  toast._t = setTimeout(() => toastEl.classList.remove("show"), 2400);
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

/* ---------- шаги и сайдбар ---------- */
function updateSteps() {
  const prepDone = !!(state.prep || (state.summary && state.summary.prep));
  const modelsDone = !!state.summary;

  $("#chk-prep").classList.toggle("done", prepDone);
  $("#chk-prep-text").textContent = prepDone
    ? "Текст обработан и сохранён"
    : "Текст ещё не обработан";
  $("#step-2").classList.toggle("done", prepDone);

  $("#chk-models").classList.toggle("done", modelsDone);
  $("#chk-models-text").textContent = modelsDone
    ? "Модели обучены и проверены"
    : "Модели ещё не посчитаны";
  $("#step-3").classList.toggle("done", modelsDone);

  ["step-2", "step-3"].forEach(id => $("#" + id).classList.remove("current"));
  if (!prepDone) $("#step-2").classList.add("current");
  else if (!modelsDone) $("#step-3").classList.add("current");
}

function renderSidebar() {
  const prep = state.prep || (state.summary && state.summary.prep);
  const sum = state.summary;

  $("#raw-chars").textContent = prep ? fmt(prep.raw_chars) : "—";
  $("#prep-tokens").textContent = prep ? fmt(prep.total_tokens) : "—";

  $("#sum-tokens").textContent = prep ? fmt(prep.total_tokens) : "—";
  $("#sum-unique").textContent = prep ? fmt(prep.unique_tokens) : "—";
  $("#sum-vocab").textContent = sum ? fmt(sum.task1.cbow.vocab_size) : "—";
  $("#sum-ncry-vocab").textContent = sum ? fmt(sum.task2.vocab_size) : "—";
}

/* ---------- карточки и таблицы ---------- */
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

/* ---------- рендер вкладок ---------- */
function renderTab() {
  const box = $("#tab-content");
  const prep = state.prep || (state.summary && state.summary.prep);
  const d = state.summary;

  $("#page-info").textContent = d ? `gensim ${d.gensim_version}` : "—";
  $("#results-title").textContent = "Результаты — РГР №4 (часть 1)";

  if (state.tab === "prep") {
    if (!prep) {
      box.innerHTML = `
        <div class="empty-tab">
          Нажмите <b>«Предобработать текст»</b> или <b>«Обучить и посчитать всё»</b> слева.
        </div>`;
      return;
    }
    box.innerHTML = `
      ${section("Статистика предобработки корпуса")}
      ${card("Символов в ru.txt", fmt(prep.raw_chars), "исходный текст")}
      ${card("Всего токенов", fmt(prep.total_tokens), "после лемматизации и стоп-слов")}
      ${card("Уникальных токенов", fmt(prep.unique_tokens), "формат лемма_POS")}
      ${card("Сегментов / строк", fmt(prep.sentences), "непустые блоки корпуса")}

      ${section("Сохранение на диск")}
      <div class="result-card wide">
        <div class="label">Файл с обработанным текстом</div>
        <div class="hint" style="font-family: Consolas, monospace; color: var(--text);">
          ${escapeHtml(prep.saved_file)}
        </div>
      </div>

      ${section("Обработанный текст (первые 60 токенов)")}
      <div class="result-card wide" style="grid-column: 1 / -1;">
        <div class="label">Пример вывода (лемма + нижний регистр + частеречный тег)</div>
        <div style="font-family: Consolas, monospace; font-size: 13px; line-height: 1.6; color: var(--text); margin-top: 6px;">
          ${escapeHtml(prep.preview)}
        </div>
      </div>
    `;
  } else if (state.tab === "train") {
    if (!d) {
      box.innerHTML = `
        <div class="empty-tab">
          Нажмите <b>«Обучить и посчитать всё»</b> слева, чтобы обучить CBOW и Skip-gram.
        </div>`;
      return;
    }
    const cbow = d.task1.cbow;
    const sg = d.task1.skipgram;

    const pairRows = d.task1.pairs_comparison.map(p => [
      `${escapeHtml(p.w1)} ↔ ${escapeHtml(p.w2)}`,
      p.cbow.toFixed(4),
      p.skipgram.toFixed(4),
      (p.delta >= 0 ? "+" : "") + p.delta.toFixed(4),
    ]);

    const wordCards = d.task1.words_comparison.map(item => {
      const rows = item.cbow.map((cItem, idx) => {
        const sItem = item.skipgram[idx] || { word: "—", similarity: 0 };
        return [
          `${idx + 1}. ${escapeHtml(cItem.word)} (${cItem.similarity.toFixed(4)})`,
          `${escapeHtml(sItem.word)} (${sItem.similarity.toFixed(4)})`,
        ];
      });
      return `
        ${section(`Ближайшие соседи для слова «${item.word}»`)}
        ${wideTable(["CBOW (dim=500, win=10)", "Skip-gram (dim=300, win=10)"], rows)}
      `;
    }).join("");

    box.innerHTML = `
      ${section("Параметры и метрики обучения (min_count = 2)")}
      ${card("CBOW · размерность", cbow.vector_size, `окно ${cbow.window} слов, sg=0`)}
      ${card("CBOW · время обучения", `${cbow.train_time_sec} с`, `словарь: ${fmt(cbow.vocab_size)} слов`)}
      ${card("Skip-gram · размерность", sg.vector_size, `окно ${sg.window} слов, sg=1`)}
      ${card("Skip-gram · время обучения", `${sg.train_time_sec} с`, `словарь: ${fmt(sg.vocab_size)} слов`)}

      ${section("Сравнение косинусного сходства контрольных пар")}
      ${wideTable(["Пара слов", "CBOW (500)", "Skip-gram (300)", "Δ (SG − CBOW)"], pairRows)}

      ${wordCards}

      ${section("Вывод по сравнению моделей")}
      <div class="result-card wide" style="grid-column: 1 / -1;">
        <div class="hint">
          <b>CBOW</b> обучается примерно в 2 раза быстрее, но сглаживает контекст, из-за чего в топ соседей чаще попадают высокочастотные сквозные слова корпуса (<code>год_NOUN</code>, <code>государство_NOUN</code>).
          <b>Skip-gram</b> требует больше времени, но лучше выделяет тематически и синтаксически связанные слова (<code>экономика_NOUN → экономический_ADJ</code>).
        </div>
      </div>
    `;
  } else if (state.tab === "ncry") {
    if (!d) {
      box.innerHTML = `
        <div class="empty-tab">
          Нажмите <b>«Обучить и посчитать всё»</b> слева, чтобы загрузить модель НКРЯ (180) и найти соседей.
        </div>`;
      return;
    }

    const blocks = d.task2.targets.map(t => {
      if (!t.found) {
        return `
          <div class="result-card">
            <div class="label">Целевое слово</div>
            <div class="value" style="font-size: 18px;">${escapeHtml(t.word)}</div>
            <div class="hint" style="color: var(--accent-hi);">
              Отсутствует в словаре модели НКРЯ (180)
            </div>
          </div>`;
      }
      const rows = t.neighbors.map((nb, i) =>
        `<tr>
          <td class="num">${i + 1}</td>
          <td>${escapeHtml(nb.word)}</td>
          <td class="num">${nb.similarity.toFixed(4)}</td>
        </tr>`
      ).join("");
      return `
        <div class="result-card wide">
          <div class="label">10 ближайших соседей · ${escapeHtml(t.word)}</div>
          <table class="tokens-table">
            <thead>
              <tr><th class="num">#</th><th>Слово</th><th class="num">Косинус</th></tr>
            </thead>
            <tbody>${rows}</tbody>
          </table>
        </div>`;
    }).join("");

    box.innerHTML = `
      ${section("Модель Национального корпуса русского языка (RusVectōrēs #180)")}
      ${card("Словарь модели", fmt(d.task2.vocab_size), "уникальных лемм с POS-тегами")}
      ${card("Размерность векторов", d.task2.vector_size, "предобученная модель НКРЯ")}
      ${section("Результаты по контрольным словам задания 2")}
      ${blocks}
    `;
  } else if (state.tab === "probe") {
    renderProbeTab(box);
  }
}

function renderProbeTab(box) {
  let resultHtml = "";
  if (state.probeResult) {
    const r = state.probeResult;
    if (!r.found) {
      resultHtml = `
        <div class="result-card wide">
          <div class="label">Результат для «${escapeHtml(r.word)}»</div>
          <div class="hint">Слово отсутствует в словаре модели НКРЯ (180).</div>
        </div>`;
    } else {
      const rows = r.neighbors.map((nb, i) => [
        `${i + 1}. ${escapeHtml(nb.word)}`,
        nb.similarity.toFixed(4),
      ]);
      resultHtml = `
        ${section(`Топ-10 ближайших соседей для «${r.word}»`)}
        ${wideTable(["Ближайший сосед", "Косинусная близость"], rows)}
      `;
    }
  }

  box.innerHTML = `
    ${section("Проверка любого слова в модели НКРЯ (180)")}
    <div class="result-card wide">
      <div class="label">Введите слово в формате лемма_POS (например: человек_NOUN, читать_VERB, красный_ADJ)</div>
      <div class="row" style="margin-top: 8px;">
        <input type="text" id="probe-input" placeholder="университет_NOUN"
               value="${state.probeResult ? escapeHtml(state.probeResult.word) : "университет_NOUN"}">
        <button id="probe-run-btn" style="flex: 0 0 140px;">🔍 Найти</button>
      </div>
    </div>
    ${resultHtml}
  `;

  $("#probe-run-btn").addEventListener("click", runProbe);
  $("#probe-input").addEventListener("keydown", e => {
    if (e.key === "Enter") runProbe();
  });
}

async function runProbe() {
  const val = $("#probe-input").value.trim();
  if (!val) return toast("Введите слово с POS-тегом");
  setStatus(`Поиск соседей для ${val}...`);
  try {
    state.probeResult = await api(`/api/ncry/query?word=${encodeURIComponent(val)}`);
    renderTab();
    setStatus("Готово");
  } catch (e) {
    toast("Ошибка: " + e.message);
    setStatus("Ошибка");
  }
}

/* ---------- загрузка и обработчики ---------- */
async function loadState() {
  try {
    setStatus("Загрузка данных...");
    const data = await api("/api/summary");
    state.summary = data.summary;
    state.prep = data.prep;
    updateSteps();
    renderSidebar();
    renderTab();
    setStatus("Готово");
  } catch (e) {
    toast("Ошибка загрузки: " + e.message);
    setStatus("Ошибка");
  }
}

async function peekTokens() {
  try {
    setStatus("Загрузка токенов...");
    const data = await api("/api/tokens?limit=200");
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
      `Токены (lemma_POS) — всего ${fmt(data.total)}, уникальных ${fmt(data.unique)}`;
    openModal("#modal-tokens");
    setStatus("Готово");
  } catch (e) {
    toast("Ошибка: " + e.message);
  }
}

$("#tabs").addEventListener("click", e => {
  const btn = e.target.closest("button[data-tab]");
  if (!btn) return;
  state.tab = btn.dataset.tab;
  document.querySelectorAll("#tabs button").forEach(b =>
    b.classList.toggle("active", b === btn)
  );
  renderTab();
});

$("#prep-btn").addEventListener("click", async () => {
  setStatus("Предобработка текста...");
  try {
    const r = await api("/api/preprocess", { method: "POST" });
    state.prep = r.prep;
    updateSteps();
    renderSidebar();
    renderTab();
    toast("Предобработка завершена");
    setStatus("Готово");
  } catch (e) {
    toast("Ошибка: " + e.message);
    setStatus("Ошибка");
  }
});

$("#build-btn").addEventListener("click", async () => {
  setStatus("Обучение CBOW/Skip-gram и загрузка НКРЯ (180)...");
  try {
    const r = await api("/api/build", { method: "POST" });
    state.summary = r.summary;
    state.prep = r.summary.prep;
    updateSteps();
    renderSidebar();
    renderTab();
    toast("Все модели посчитаны");
    setStatus("Готово");
  } catch (e) {
    toast("Ошибка: " + e.message);
    setStatus("Ошибка");
  }
});

$("#peek-btn").addEventListener("click", peekTokens);
$("#peek-refresh").addEventListener("click", peekTokens);

$("#open-summary-btn").addEventListener("click", async () => {
  try {
    const data = await api("/api/summary");
    $("#summary-json").textContent = JSON.stringify(data, null, 2);
    openModal("#modal-summary");
  } catch (e) {
    toast("Ошибка: " + e.message);
  }
});

loadState();