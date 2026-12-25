const state = {
  tab: "overview",
  dataset: null,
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
  toast._t = setTimeout(() => toastEl.classList.remove("show"), 2600);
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

/* модалки */
document.querySelectorAll("[data-close]").forEach(btn =>
  btn.addEventListener("click", () => btn.closest(".modal").classList.remove("open"))
);
document.querySelectorAll(".modal").forEach(m =>
  m.addEventListener("click", e => { if (e.target === m) m.classList.remove("open"); })
);

function updateSidebar() {
  const ds = state.dataset;
  const sum = state.summary;

  $("#ds-total").textContent = ds ? ds.total : "—";
  $("#ds-split").textContent = ds ? `${ds.train_size} / ${ds.val_size}` : "—";

  const trained = !!sum;
  $("#chk-trained").classList.toggle("done", trained);
  $("#chk-trained-text").textContent = trained
    ? "Модель дообучена и сохранена"
    : "Модель ещё не дообучена";
  $("#step-2").classList.toggle("done", trained);
  $("#step-3").classList.toggle("done", trained);

  $("#sum-acc").textContent = sum ? `${(sum.eval_accuracy * 100).toFixed(1)}%` : "—";
  $("#sum-loss").textContent = sum ? sum.eval_loss.toFixed(4) : "—";
  $("#sum-time").textContent = sum ? `${sum.train_time_sec} с` : "—";
  $("#sum-dev").textContent = sum ? sum.device : "—";
  $("#header-info").textContent = sum ? `${sum.model_name} · max_len=${sum.max_length}` : "Вариант 1 · [CLS] Head";
}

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

function renderTab() {
  const box = $("#tab-content");
  const d = state.summary;

  if (state.tab === "overview") {
    if (!d) {
      box.innerHTML = `<div class="empty-tab">Нажмите <b>«Запустить дообучение BERT»</b> слева для старта обучения.</div>`;
      return;
    }
    const tok = d.tokenization_demo;
    box.innerHTML = `
      ${section("Архитектура модели (Вариант 1)")}
      ${card("Базовый энкодер", escapeHtml(d.model_name), "предобученный трансформер")}
      ${card("Размерность [CLS]", d.hidden_size, `выходной слой nn.Linear(${d.hidden_size}, ${d.num_labels})`)}
      ${card("Функция потерь", d.loss_fn, "многоклассовая классификация")}
      ${card("Шедулер LR", `lr = ${d.learning_rate}`, d.scheduler)}

      ${section("Пример работы AutoTokenizer ([CLS] и [SEP])")}
      <div class="result-card wide" style="grid-column: 1 / -1;">
        <div class="label">Исходный текст</div>
        <div style="font-size: 13px; color: var(--text);">${escapeHtml(tok.raw_text)}</div>
        <div class="label" style="margin-top: 8px;">Subword-токены</div>
        <div style="font-family: Consolas, monospace; font-size: 12px; color: var(--accent-hi);">
          ${escapeHtml(tok.subwords.join(" | "))}
        </div>
        <div class="label" style="margin-top: 8px;">Последовательность со служебными токенами</div>
        <div style="font-family: Consolas, monospace; font-size: 12px; color: var(--text-dim);">
          ${escapeHtml(tok.decoded_with_special)}
        </div>
      </div>
    `;
  } else if (state.tab === "metrics") {
    if (!d) {
      box.innerHTML = `<div class="empty-tab">Сначала запустите обучение слева.</div>`;
      return;
    }
    const rows = d.epoch_logs.map(r => `
      <tr>
        <td class="num">${r.epoch}</td>
        <td class="num">${r.eval_loss.toFixed(4)}</td>
        <td class="num">${(r.eval_accuracy * 100).toFixed(1)}%</td>
      </tr>
    `).join("");

    box.innerHTML = `
      ${section("Итоговые показатели")}
      ${card("Validation Accuracy", `${(d.eval_accuracy * 100).toFixed(1)}%`, `на ${d.dataset.val_size} примерах`)}
      ${card("Validation Loss", d.eval_loss.toFixed(4), "CrossEntropyLoss")}
      ${card("Время обучения", `${d.train_time_sec} с`, `устройство: ${d.device}`)}
      ${card("Режим энкодера", d.freeze_encoder ? "Заморожен" : "Full fine-tuning", `max_length = ${d.max_length}`)}

      ${section("Динамика по эпохам")}
      <div class="result-card wide" style="grid-column: 1 / -1;">
        <table class="tokens-table">
          <thead>
            <tr><th class="num">Эпоха</th><th class="num">Eval Loss</th><th class="num">Eval Accuracy</th></tr>
          </thead>
          <tbody>${rows}</tbody>
        </table>
      </div>
    `;
  } else if (state.tab === "val") {
    if (!d) {
      box.innerHTML = `<div class="empty-tab">Сначала запустите обучение слева.</div>`;
      return;
    }
    const rows = d.val_predictions.map((p, i) => `
      <tr>
        <td class="num">${i + 1}</td>
        <td>${escapeHtml(p.text)}</td>
        <td>${escapeHtml(p.true_label)}</td>
        <td>${escapeHtml(p.pred_label)}</td>
        <td class="num">${(p.confidence * 100).toFixed(1)}%</td>
      </tr>
    `).join("");

    box.innerHTML = `
      ${section("Предсказания на валидационной выборке")}
      <div class="result-card wide" style="grid-column: 1 / -1;">
        <table class="tokens-table">
          <thead>
            <tr>
              <th class="num">#</th>
              <th>Текст</th>
              <th>Истинный класс</th>
              <th>Предсказание BERT</th>
              <th class="num">Уверенность</th>
            </tr>
          </thead>
          <tbody>${rows}</tbody>
        </table>
      </div>
    `;
  } else if (state.tab === "probe") {
    renderProbeTab(box);
  }
}

function renderProbeTab(box) {
  let resHtml = "";
  if (state.probeResult) {
    const r = state.probeResult;
    const rows = r.probabilities.map(p => `
      <tr>
        <td>${escapeHtml(p.label)}</td>
        <td class="num">${(p.prob * 100).toFixed(2)}%</td>
      </tr>
    `).join("");

    resHtml = `
      ${section("Результат классификации")}
      ${card("Предсказанный класс", escapeHtml(r.label), `уверенность: ${(r.confidence * 100).toFixed(1)}%`, true)}
      <div class="result-card wide">
        <div class="label">Распределение вероятностей (Softmax)</div>
        <table class="tokens-table">
          <thead><tr><th>Класс</th><th class="num">Вероятность</th></tr></thead>
          <tbody>${rows}</tbody>
        </table>
      </div>
    `;
  }

  box.innerHTML = `
    ${section("Проверка произвольного русского текста")}
    <div class="result-card wide" style="grid-column: 1 / -1;">
      <div class="label">Введите предложение для классификации дообученной моделью BERT</div>
      <div class="row" style="margin-top: 8px;">
        <input type="text" id="probe-input" placeholder="Например: Модель отлично справилась с классификацией текстов!"
               value="${state.probeResult ? escapeHtml(state.probeResult.text) : "Модель отлично справилась с классификацией текстов!"}">
        <button id="probe-btn" style="flex: 0 0 160px;">🔍 Классифицировать</button>
      </div>
    </div>
    ${resHtml}
  `;

  $("#probe-btn").addEventListener("click", runProbe);
  $("#probe-input").addEventListener("keydown", e => { if (e.key === "Enter") runProbe(); });
}

async function runProbe() {
  const text = $("#probe-input").value.trim();
  if (!text) return toast("Введите текст");
  setStatus("Классификация текста...");
  try {
    state.probeResult = await api("/api/predict", {
      method: "POST",
      body: JSON.stringify({ text }),
    });
    renderTab();
    setStatus("Готово");
  } catch (e) {
    toast("Ошибка: " + e.message);
    setStatus("Ошибка");
  }
}

$("#tabs").addEventListener("click", e => {
  const btn = e.target.closest("button[data-tab]");
  if (!btn) return;
  state.tab = btn.dataset.tab;
  document.querySelectorAll("#tabs button").forEach(b => b.classList.toggle("active", b === btn));
  renderTab();
});

$("#train-btn").addEventListener("click", async () => {
  setStatus("Загрузка BERT и дообучение (это займёт 10–30 секунд)...");
  try {
    const payload = {
      model_name: $("#cfg-model").value,
      max_length: Number($("#cfg-maxlen").value),
      lr: Number($("#cfg-lr").value),
      epochs: Number($("#cfg-epochs").value),
      freeze_encoder: $("#cfg-freeze").checked,
    };
    const r = await api("/api/train", {
      method: "POST",
      body: JSON.stringify(payload),
    });
    state.summary = r.summary;
    updateSidebar();
    renderTab();
    toast("Дообучение BERT завершено");
    setStatus("Готово");
  } catch (e) {
    toast("Ошибка: " + e.message);
    setStatus("Ошибка");
  }
});

$("#open-ds-btn").addEventListener("click", () => {
  $("#modal-title").textContent = "data/sample_cls.jsonl";
  $("#modal-pre").textContent = JSON.stringify(state.dataset?.items || [], null, 2);
  $("#modal-json").classList.add("open");
});

$("#open-json-btn").addEventListener("click", () => {
  $("#modal-title").textContent = "outputs/bert_cls_summary.json";
  $("#modal-pre").textContent = JSON.stringify(state.summary || {}, null, 2);
  $("#modal-json").classList.add("open");
});

async function init() {
  try {
    const data = await api("/api/state");
    state.dataset = data.dataset;
    state.summary = data.summary;
    updateSidebar();
    renderTab();
  } catch (e) {
    toast("Ошибка загрузки: " + e.message);
  }
}

init();