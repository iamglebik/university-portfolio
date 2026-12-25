const HRStorage = new THashStorage();
let lastAction = '—';

function updateUIStats() {
    const totalElement = document.getElementById('total-count');
    const actionElement = document.getElementById('last-action');
    
    if (totalElement) {
        totalElement.textContent = HRStorage.Count();
    }
    
    if (actionElement) {
        actionElement.textContent = lastAction;
    }
}

function setLastAction(action) {
    lastAction = action;
    updateUIStats();
}

function displayJsonTable(data) {
    const container = document.getElementById('json-table-container');
    if (!container) return;
    
    if (!data || data.length === 0) {
        container.innerHTML = '<p>Нет данных для отображения</p>';
        return;
    }
    
    let html = '<h3>📊 Данные из JSON-файла (сотрудники)</h3>';
    html += '<table class="json-table">';
    html += '<thead><tr>';
    html += '<th>Табельный номер</th><th>ФИО</th><th>Должность</th><th>Отдел</th><th>Дата приема</th>';
    html += '</tr></thead><tbody>';
    
    for (let i = 0; i < data.length; i++) {
        const emp = data[i];
        html += '<tr>';
        html += `<td>${emp.id}</td>`;
        html += `<td>${emp.fullName}</td>`;
        html += `<td>${emp.position}</td>`;
        html += `<td>${emp.department}</td>`;
        html += `<td>${emp.hireDate}</td>`;
        html += '</tr>';
    }
    
    html += '</tbody></table>';
    container.innerHTML = html;
}

function loadJsonData() {
    console.clear();
    console.log('=== ЗАГРУЗКА ДАННЫХ ИЗ JSON-ФАЙЛА (AJAX) ===');
    
    const container = document.getElementById('json-table-container');
    if (container) {
        container.innerHTML = '<div class="loading">⏳ Загрузка данных...</div>';
    }
    
    const xhr = new XMLHttpRequest();
    xhr.open('GET', 'data/employees.json', true);
    xhr.timeout = 5000;
    
    xhr.onreadystatechange = function() {
        if (xhr.readyState === 4) {
            if (xhr.status === 200) {
                try {
                    const data = JSON.parse(xhr.responseText);
                    console.log(`✅ Данные загружены успешно. Найдено ${data.length} записей.`);
                    displayJsonTable(data);
                    console.log('📋 Таблица сотрудников отображена на странице');
                } catch (e) {
                    console.error('❌ Ошибка парсинга JSON:', e);
                    if (container) {
                        container.innerHTML = '<div class="error">❌ Ошибка обработки JSON</div>';
                    }
                }
            } else {
                console.error(`❌ Ошибка HTTP: ${xhr.status}`);
                if (container) {
                    container.innerHTML = `<div class="error">❌ Ошибка загрузки: ${xhr.status}</div>`;
                }
            }
        }
    };
    
    xhr.onerror = function() {
        console.error('❌ Сетевая ошибка при загрузке JSON');
        if (container) {
            container.innerHTML = '<div class="error">❌ Ошибка сети. Проверьте подключение.</div>';
        }
    };
    
    xhr.ontimeout = function() {
        console.error('❌ Превышено время ожидания');
        if (container) {
            container.innerHTML = '<div class="error">❌ Превышено время ожидания ответа</div>';
        }
    };
    
    xhr.send();
}

function downloadJsonFile() {
    console.log('⬇️ Запрос на скачивание JSON-файла...');
    window.location.href = '/download/employees';
}