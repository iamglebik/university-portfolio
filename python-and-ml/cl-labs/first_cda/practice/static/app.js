const state = {
  lang: "ru",
  lemmatized: true,
  sort: "freq",
  order: "desc",
  prefix: "",
  offset: 0,
  limit: 500,
  total: 0,
  items: [],
  selected: null,
};

const $ = (sel) => document.querySelector(sel);
const statusEl = $("#status");
const toastEl  = $("#toast");

function setStatus(msg) {
  statusEl.textContent = msg;
}

function toast(msg) {
  toastEl.textContent = msg;
  toastEl.classList.add("show");
  clearTimeout(toast._t);
  toast._t = setTimeout(() => toastEl.classList.remove("show"), 2200);
}

function lemmaParam() {
  return state.lemmatized ? "1" : "0";
}

async function api(path, opts = {}) {
  const res = await fetch(path, {
    headers: { "Content-Type": "application/json" },
    ...opts,
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.error || res.statusText);
  }
  return res.json();
}

async function loadStats() {
  const data = await api(`/api/stats/${state.lang}?lemmatized=${lemmaParam()}`);
  $("#stat-unique").textContent = data.unique.toLocaleString("ru-RU");
  $("#stat-total").textContent  = data.total.toLocaleString("ru-RU");
  $("#table-title").textContent = `Словарь: ${data.name}`;
}

async function loadWords() {
  const params = new URLSearchParams({
    sort: state.sort,
    order: state.order,
    offset: state.offset,
    limit: state.limit,
    lemmatized: lemmaParam(),
  });
  if (state.prefix) params.set("prefix", state.prefix);

  const data = await api(`/api/words/${state.lang}?${params}`);
  state.total = data.total;
  state.items = data.items;

  renderTable();
  renderPager();

  const mode = state.lemmatized ? "лемм" : "словоформ";
  setStatus(`Показано ${mode}: ${data.items.length} из ${data.total.toLocaleString("ru-RU")}`);
}

function renderTable() {
  const tbody = $("#words-body");
  tbody.innerHTML = "";

  if (!state.items.length) {
    const tr = document.createElement("tr");
    tr.innerHTML = `<td colspan="2" class="empty">Ничего не найдено</td>`;
    tbody.appendChild(tr);
    return;
  }

  for (const { word, freq } of state.items) {
    const tr = document.createElement("tr");
    tr.dataset.word = word;
    tr.innerHTML = `
      <td>${escapeHtml(word)}</td>
      <td class="num">${freq.toLocaleString("ru-RU")}</td>
    `;
    if (state.selected === word) tr.classList.add("selected");

    tr.addEventListener("click", () => {
      state.selected = word;
      document.querySelectorAll("#words-body tr")
        .forEach(r => r.classList.remove("selected"));
      tr.classList.add("selected");
      setStatus(`Выбрано: ${word}`);
    });

    tbody.appendChild(tr);
  }
}

function renderPager() {
  const from = state.offset + 1;
  const to   = Math.min(state.offset + state.limit, state.total);
  $("#page-info").textContent = state.total
    ? `${from.toLocaleString("ru-RU")}–${to.toLocaleString("ru-RU")}`
    : "0";
  $("#prev-page").disabled = state.offset === 0;
  $("#next-page").disabled = state.offset + state.limit >= state.total;
}

function escapeHtml(s) {
  return s.replace(/[&<>"']/g, c => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  }[c]));
}

document.querySelectorAll(".sort-btn").forEach(btn => {
  btn.addEventListener("click", () => {
    state.sort = btn.dataset.sort;
    state.order = btn.dataset.order;
    state.offset = 0;
    state.prefix = "";
    $("#search-input").value = "";
    loadWords();
  });
});

document.querySelectorAll("thead th").forEach(th => {
  th.addEventListener("click", () => {
    if (!th.dataset.sort) return;
    if (state.sort === th.dataset.sort) {
      state.order = state.order === "asc" ? "desc" : "asc";
    } else {
      state.sort = th.dataset.sort;
      state.order = th.dataset.sort === "freq" ? "desc" : "asc";
    }
    state.offset = 0;
    loadWords();
  });
});

$("#search-btn").addEventListener("click", () => {
  state.prefix = $("#search-input").value.trim();
  state.offset = 0;
  loadWords();
});

$("#clear-search").addEventListener("click", () => {
  $("#search-input").value = "";
  state.prefix = "";
  state.offset = 0;
  loadWords();
});

$("#search-input").addEventListener("keydown", (e) => {
  if (e.key === "Enter") $("#search-btn").click();
});

$("#prev-page").addEventListener("click", () => {
  state.offset = Math.max(0, state.offset - state.limit);
  loadWords();
});

$("#next-page").addEventListener("click", () => {
  state.offset += state.limit;
  loadWords();
});

$("#lang-select").addEventListener("change", (e) => {
  state.lang = e.target.value;
  state.offset = 0;
  state.prefix = "";
  state.selected = null;
  $("#search-input").value = "";
  reload();
});

$("#lemma-toggle").addEventListener("change", (e) => {
  state.lemmatized = e.target.checked;
  state.offset = 0;
  state.selected = null;
  reload();
});

function openModal(id) {
  $(id).classList.add("open");
}

function closeModal(el) {
  el.closest(".modal").classList.remove("open");
}

document.querySelectorAll("[data-close]").forEach(btn => {
  btn.addEventListener("click", () => closeModal(btn));
});

document.querySelectorAll(".modal").forEach(m => {
  m.addEventListener("click", (e) => {
    if (e.target === m) m.classList.remove("open");
  });
});

$("#fix-btn").addEventListener("click", () => {
  $("#fix-old").value = state.selected || "";
  $("#fix-new").value = "";
  openModal("#modal-fix");
  setTimeout(() => $("#fix-new").focus(), 50);
});

$("#fix-confirm").addEventListener("click", async () => {
  const oldW = $("#fix-old").value.trim();
  const newW = $("#fix-new").value.trim();
  if (!oldW || !newW) return toast("Заполните оба поля");

  try {
    const r = await api(`/api/fix/${state.lang}`, {
      method: "POST",
      body: JSON.stringify({ old: oldW, new: newW, lemmatized: state.lemmatized }),
    });
    if (r.ok) {
      toast(`«${oldW}» → «${newW}»`);
      closeModal($("#fix-confirm"));
      await reload();
    } else {
      toast("Слово не найдено");
    }
  } catch (e) {
    toast("Ошибка: " + e.message);
  }
});

$("#add-btn").addEventListener("click", () => {
  $("#add-word").value = "";
  openModal("#modal-add");
  setTimeout(() => $("#add-word").focus(), 50);
});

$("#add-confirm").addEventListener("click", async () => {
  const w = $("#add-word").value.trim();
  if (!w) return toast("Введите слово");

  try {
    await api(`/api/add/${state.lang}`, {
      method: "POST",
      body: JSON.stringify({ word: w, lemmatized: state.lemmatized }),
    });
    toast(`Добавлено: «${w.toLowerCase()}»`);
    closeModal($("#add-confirm"));
    await reload();
  } catch (e) {
    toast("Ошибка: " + e.message);
  }
});

$("#delete-btn").addEventListener("click", () => {
  $("#delete-word").value = state.selected || "";
  openModal("#modal-delete");
});

$("#delete-confirm").addEventListener("click", async () => {
  const w = $("#delete-word").value.trim();
  if (!w) return toast("Введите слово");

  try {
    const r = await api(`/api/delete/${state.lang}`, {
      method: "POST",
      body: JSON.stringify({ word: w, lemmatized: state.lemmatized }),
    });
    if (r.ok) {
      toast(`Удалено: «${w}»`);
      state.selected = null;
      closeModal($("#delete-confirm"));
      await reload();
    } else {
      toast("Слово не найдено");
    }
  } catch (e) {
    toast("Ошибка: " + e.message);
  }
});

$("#upload-btn").addEventListener("click", () => $("#file-input").click());

$("#file-input").addEventListener("change", async (e) => {
  const file = e.target.files[0];
  if (!file) return;

  const fd = new FormData();
  fd.append("file", file);
  fd.append("lemmatized", state.lemmatized ? "1" : "0");

  setStatus(`Загрузка ${file.name}...`);
  try {
    const res = await fetch(`/api/upload/${state.lang}`, {
      method: "POST",
      body: fd,
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || "ошибка");
    toast(`Из «${data.filename}» добавлено: ${data.added.toLocaleString("ru-RU")}`);
    await reload();
  } catch (err) {
    toast("Ошибка: " + err.message);
  } finally {
    e.target.value = "";
  }
});

$("#build-btn").addEventListener("click", async () => {
  const ok = confirm(
    `Собрать корпус для языка «${state.lang}»?\n` +
    `Это может занять несколько минут.\n` +
    `Будут построены ОБА словаря: с лемматизацией и без.`
  );
  if (!ok) return;

  setStatus("Сборка корпуса... это может занять время");
  try {
    const data = await api(`/api/build/${state.lang}`, { method: "POST" });
    if (data.ok) {
      toast(`Готово! Уникальных лемм: ${data.unique.toLocaleString("ru-RU")}`);
      await reload();
    }
  } catch (e) {
    toast("Ошибка сборки: " + e.message);
    setStatus("Ошибка сборки корпуса");
  }
});

document.addEventListener("keydown", (e) => {
  if (e.key === "Escape") {
    document.querySelectorAll(".modal.open").forEach(m => m.classList.remove("open"));
  }
});

async function reload() {
  await loadStats();
  await loadWords();
}

reload();