const state = {
  mode: "with_preprocessing",
  tab: "corpus",
  vecMethod: "tfidf",
  summary: null,
};

const $ = (s) => document.querySelector(s);
const statusEl = $("#status");
const toastEl  = $("#toast");

function setStatus(m) { statusEl.textContent = m; }

function toast(m) {
  toastEl.textContent = m;
  toastEl.classList.add("show");
  clearTimeout(toast._t);
  toast._t = setTimeout(() => toastEl.classList.remove("show"), 2300);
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

function escapeHtml(s) {
  return String(s).replace(/[&<>"']/g, c => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  }[c]));
}

function openModal(id) { $(id).classList.add("open"); }
function closeModal(el) { el.closest(".modal").classList.remove("open"); }
document.querySelectorAll("[data-close]").forEach(btn =>
  btn.addEventListener("click", () => closeModal(btn))
);
document.querySelectorAll(".modal").forEach(m =>
  m.addEventListener("click", e => { if (e.target === m) m.classList.remove("open"); })
);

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
    <div class="result-card wide" style="grid-column: 1 / -1;">
      <div style="overflow-x: auto;">
        <table class="tokens-table">
          <thead><tr>${th}</tr></thead>
          <tbody>${tr}</tbody>
        </table>
      </div>
    </div>`;
}

function renderSidebar() {
  const d = state.summary;
  if (!d) return;
  const activeBlock = d[state.mode];
  const mBlock = activeBlock.methods[state.vecMethod];

  $("#st-total").textContent = d.corpus_size;
  $("#st-pos").textContent = d.positive_count;
  $("#st-neg").textContent = d.negative_count;
  $("#st-vocab").textContent = mBlock.vocab_size;
  $("#st-tests").textContent = d.test_count;
}

function renderTab() {
  const d = state.summary;
  const box = $("#tab-content");
  if (!d) return;

  const modeTitle = state.mode === "with_preprocessing"
    ? "С предобработкой"
    : "Без предобработки";
  $("#page-info").textContent = modeTitle;
  $("#results-title").textContent = `Результаты — ${modeTitle}`;

  if (state.tab === "corpus") {
    const rows = d.corpus.map(item => [
      `${item.id}. ${escapeHtml(item.raw)}`,
      `<code>${escapeHtml(item.preprocessed || "—")}</code>`,
      escapeHtml(item.sentiment),
    ]);
    box.innerHTML = `
      ${section("Обучающий корпус (уникальные отзывы об онлайн-курсах)")}
      ${wideTable(["Исходный отзыв", "После предобработки (леммы без стоп-слов)", "Класс"], rows)}
    `;
  } else if (state.tab === "matrices") {
    const mBlock = d[state.mode].methods[state.vecMethod];
    const headers = ["Документ", ...mBlock.vocab];
    const rows = mBlock.train_matrix.map((row, idx) => [
      `Отзыв #${idx + 1}`,
      ...row.map(v => String(v)),
    ]);

    box.innerHTML = `
      ${section("Выбор метода векторизации")}
      <div class="result-card wide" style="grid-column: 1 / -1;">
        <div class="seg" id="vec-seg">
          <button data-vec="onehot" class="${state.vecMethod === "onehot" ? "active" : ""}">One-Hot Encoding</button>
          <button data-vec="tf" class="${state.vecMethod === "tf" ? "active" : ""}">TF (Term Frequency)</button>
          <button data-vec="tfidf" class="${state.vecMethod === "tfidf" ? "active" : ""}">TF-IDF</button>
        </div>
        <div class="hint">
          Размер словаря: <b>${mBlock.vocab_size}</b> признаков.
        </div>
      </div>
      ${section(`Матрица признаков (${state.vecMethod.toUpperCase()})`)}
      ${wideTable(headers, rows)}
    `;

    $("#vec-seg").addEventListener("click", e => {
      const btn = e.target.closest("button[data-vec]");
      if (!btn) return;
      state.vecMethod = btn.dataset.vec;
      renderSidebar();
      renderTab();
    });
  } else if (state.tab === "predict") {
    const mBlock = d[state.mode].methods[state.vecMethod];
    const blocks = mBlock.test_predictions.map(p => {
      const activeStr = p.active_tokens.length
        ? p.active_tokens.map(t => `${escapeHtml(t.token)} (${t.weight})`).join(", ")
        : "нет активных признаков из словаря";
      return `
        <div class="result-card wide" style="grid-column: 1 / -1;">
          <div class="label">Тестовый отзыв #${p.test_index} · ${state.vecMethod.toUpperCase()}</div>
          <div class="value" style="font-size: 18px;">${escapeHtml(p.raw_phrase)}</div>
          <div class="hint">
            <b>Представление в модели:</b> <code>${escapeHtml(p.processed_phrase || "—")}</code><br>
            <b>Активные признаки:</b> ${activeStr}<br>
            <b>Итог:</b> <b>${escapeHtml(p.sentiment)}</b> · Вероятность класса 1: <b>${p.prob_pos}%</b> (класс 0: ${p.prob_neg}%)
          </div>
        </div>`;
    }).join("");

    box.innerHTML = `
      ${section("Метод векторизации для просмотра предсказаний")}
      <div class="result-card wide" style="grid-column: 1 / -1;">
        <div class="seg" id="vec-seg-pred">
          <button data-vec="onehot" class="${state.vecMethod === "onehot" ? "active" : ""}">One-Hot Encoding</button>
          <button data-vec="tf" class="${state.vecMethod === "tf" ? "active" : ""}">TF (Term Frequency)</button>
          <button data-vec="tfidf" class="${state.vecMethod === "tfidf" ? "active" : ""}">TF-IDF</button>
        </div>
      </div>
      ${section("Предсказания логистической регрессии для тестовых отзывов")}
      ${blocks}
    `;

    $("#vec-seg-pred").addEventListener("click", e => {
      const btn = e.target.closest("button[data-vec]");
      if (!btn) return;
      state.vecMethod = btn.dataset.vec;
      renderSidebar();
      renderTab();
    });
} else if (state.tab === "compare") {
    const active = d[state.mode];
    const testCount = active.methods.onehot.test_predictions.length;

    const allTestsRows = [];
    for (let i = 0; i < testCount; i++) {
      const oh = active.methods.onehot.test_predictions[i];
      const tf = active.methods.tf.test_predictions[i];
      const tfidf = active.methods.tfidf.test_predictions[i];
      const deltaTfOh = (tf.prob_pos - oh.prob_pos).toFixed(2);
      allTestsRows.push([
        `#${i + 1}: ${escapeHtml(oh.raw_phrase)}`,
        `${oh.prob_pos}% (${oh.prediction})`,
        `${tf.prob_pos}% (${tf.prediction})`,
        `${tfidf.prob_pos}% (${tfidf.prediction})`,
        `${Number(deltaTfOh) >= 0 ? "+" : ""}${deltaTfOh} п.п.`,
      ]);
    }

    const prepVsRawRows = ["onehot", "tf", "tfidf"].map(k => {
      const rawTp = d.without_preprocessing.methods[k].test_predictions[1]
        || d.without_preprocessing.methods[k].test_predictions[0];
      const prepTp = d.with_preprocessing.methods[k].test_predictions[1]
        || d.with_preprocessing.methods[k].test_predictions[0];
      return [
        k.toUpperCase(),
        `${rawTp.prob_pos}% (${rawTp.prediction})`,
        `${prepTp.prob_pos}% (${prepTp.prediction})`,
        `${(prepTp.prob_pos - rawTp.prob_pos >= 0 ? "+" : "")}${(prepTp.prob_pos - rawTp.prob_pos).toFixed(2)} п.п.`,
      ];
    });

    box.innerHTML = `
      ${section(`Сравнение One-Hot, TF и TF-IDF по всем тестовым отзывам (${modeTitle})`)}
      ${wideTable(
        ["Тестовый отзыв", "One-Hot P(1)", "TF P(1)", "TF-IDF P(1)", "Δ (TF − One-Hot)"],
        allTestsRows
      )}

      ${section("Влияние предобработки на отзыве с повторами (#2)")}
      ${wideTable(["Метод", "Без предобработки", "С предобработкой", "Разница P(1)"], prepVsRawRows)}

      ${section("Итоговые выводы")}
      <div class="result-card wide" style="grid-column: 1 / -1;">
        <div class="hint">
          <b>1. Когда One-Hot и TF совпадают:</b> в отзыве #1 каждое слово встречается по 1 разу, поэтому бинарный вектор One-Hot и частотный вектор TF идентичны[cite: 19].<br>
          <b>2. Когда видна разница One-Hot и TF:</b> в отзывах #2, #3 и #4 ключевые оценочные слова повторяются (<code>отличный</code>, <code>ужасный</code>, <code>скучный</code>). One-Hot ставит им вес <code>1</code>, а TF — <code>2</code> или <code>3</code>, поэтому уверенность модели на TF заметно выше.<br>
          <b>3. Особенность TF-IDF:</b> нормирует вектор по L2-норме и снижает вес частых слов корпуса (например, <code>курс</code>), делая оценки более сглаженными по сравнению с «сырым» TF[cite: 18, 19].
        </div>
      </div>
    `;
  }
}

async function init() {
  setStatus("Загрузка результатов...");
  try {
    const r = await api("/api/summary");
    state.summary = r.summary;
    renderSidebar();
    renderTab();
    setStatus("Готово");
  } catch (e) {
    toast("Ошибка: " + e.message);
    setStatus("Ошибка");
  }
}

$("#mode-select").addEventListener("change", e => {
  state.mode = e.target.value;
  renderSidebar();
  renderTab();
});

$("#tabs").addEventListener("click", e => {
  const btn = e.target.closest("button[data-tab]");
  if (!btn) return;
  state.tab = btn.dataset.tab;
  document.querySelectorAll("#tabs button").forEach(b =>
    b.classList.toggle("active", b === btn)
  );
  renderTab();
});

$("#recalc-btn").addEventListener("click", async () => {
  setStatus("Пересчёт моделей...");
  try {
    const r = await api("/api/rebuild", { method: "POST", body: JSON.stringify({}) });
    state.summary = r.summary;
    renderSidebar();
    renderTab();
    toast("Модели пересчитаны");
    setStatus("Готово");
  } catch (e) {
    toast("Ошибка: " + e.message);
    setStatus("Ошибка");
  }
});

$("#add-test-btn").addEventListener("click", () => {
  $("#extra-test-input").value = "";
  openModal("#modal-test");
});

$("#save-test-btn").addEventListener("click", async () => {
  const txt = $("#extra-test-input").value.trim();
  if (!txt) return toast("Введите текст отзыва");
  $("#modal-test").classList.remove("open");
  setStatus("Пересчёт с новым тестовым отзывом...");
  try {
    const r = await api("/api/rebuild", {
      method: "POST",
      body: JSON.stringify({ extra_test: txt }),
    });
    state.summary = r.summary;
    renderSidebar();
    renderTab();
    toast("Тестовый отзыв добавлен");
    setStatus("Готово");
  } catch (e) {
    toast("Ошибка: " + e.message);
    setStatus("Ошибка");
  }
});

$("#open-json-btn").addEventListener("click", async () => {
  try {
    const r = await api("/api/summary");
    $("#json-view").textContent = JSON.stringify(r.summary, null, 2);
    openModal("#modal-json");
  } catch (e) {
    toast("Ошибка: " + e.message);
  }
});

init();