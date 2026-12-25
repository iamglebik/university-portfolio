function addEmployeeHandler() {
    console.clear();
    console.log('=== ДОБАВЛЕНИЕ НОВОГО СОТРУДНИКА (ООП) ===');
    
    let key = prompt('Введите табельный номер сотрудника (например: ТН-001):', 'ТН-');
    if (key === null) {
        console.log('Операция отменена пользователем.');
        return;
    }
    
    let fio = prompt('Введите ФИО сотрудника:', 'Иванов И.И.');
    if (fio === null) return;
    
    let position = prompt('Введите должность:', 'Инженер');
    if (position === null) return;
    
    let hireDate = prompt('Введите дату приема (ДД.ММ.ГГГГ):', '01.02.2025');
    if (hireDate === null) return;
    
    const employeeInfo = {
        fio: fio,
        position: position,
        hireDate: hireDate,
        fullInfo: `${fio}, ${position}, принят ${hireDate}`
    };
    
    if (HRStorage.AddValue(key, employeeInfo)) {
        setLastAction(`Добавление: ${key}`);
        console.log(`\nТекущий список сотрудников:`);
        console.log(HRStorage.getAllInfo());
    }
}

function deleteEmployeeHandler() {
    console.clear();
    console.log('=== УДАЛЕНИЕ СОТРУДНИКА (ООП) ===');
    
    const keys = HRStorage.GetKeys();
    
    if (keys.length === 0) {
        console.log('В базе данных нет сотрудников для удаления.');
        return;
    }
    
    console.log('Существующие сотрудники:');
    keys.forEach(key => {
        const emp = HRStorage.GetValue(key);
        const empName = emp?.fio || emp?.fullInfo || 'Нет данных';
        console.log(`  - ${key}: ${empName}`);
    });
    
    let key = prompt('Введите табельный номер сотрудника для удаления:', '');
    if (key === null) {
        console.log('Операция отменена пользователем.');
        return;
    }
    
    if (HRStorage.DeleteValue(key)) {
        setLastAction(`Удаление: ${key}`);
        console.log('\n' + HRStorage.getAllInfo());
    }
}

function getEmployeeHandler() {
    console.clear();
    console.log('=== ПОИСК ИНФОРМАЦИИ О СОТРУДНИКЕ (ООП) ===');
    
    const keys = HRStorage.GetKeys();
    
    if (keys.length === 0) {
        console.log('В базе данных нет сотрудников.');
        return;
    }
    
    console.log('Доступные табельные номера:');
    keys.forEach(key => console.log(`  - ${key}`));
    
    let key = prompt('Введите табельный номер сотрудника:', '');
    if (key === null) {
        console.log('Операция отменена пользователем.');
        return;
    }
    
    const value = HRStorage.GetValue(key);
    if (value !== undefined) {
        setLastAction(`Поиск: ${key}`);
        if (typeof value === 'object' && value !== null) {
            console.log(`📋 Табельный номер: ${key}`);
            console.log(`   ФИО: ${value.fio || 'Не указано'}`);
            console.log(`   Должность: ${value.position || 'Не указана'}`);
            console.log(`   Дата приема: ${value.hireDate || 'Не указана'}`);
        } else {
            console.log(`📋 Табельный номер: ${key} | Информация: ${value}`);
        }
    } else {
        console.log(`❌ нет информации о сотруднике с табельным номером ${key}`);
    }
}

function listAllEmployeesHandler() {
    console.clear();
    console.log('=== ПЕРЕЧЕНЬ ВСЕХ СОТРУДНИКОВ (ООП) ===');
    console.log(HRStorage.getAllInfo());
    setLastAction('Просмотр всех');
}

function addSampleData() {
    console.clear();
    console.log('=== ЗАГРУЗКА ТЕСТОВЫХ ДАННЫХ ИЗ JSON ФАЙЛА ===');
    
    const xhr = new XMLHttpRequest();
    xhr.open('GET', 'data/employees.json', true);
    xhr.timeout = 5000;
    
    xhr.onreadystatechange = function() {
        if (xhr.readyState === 4) {
            if (xhr.status === 200) {
                try {
                    const data = JSON.parse(xhr.responseText);
                    
                    HRStorage.Reset();
                    
                    for (let i = 0; i < data.length; i++) {
                        const emp = data[i];
                        const employeeInfo = {
                            fio: emp.fullName,
                            position: emp.position,
                            hireDate: emp.hireDate,
                            department: emp.department,
                            fullInfo: `${emp.fullName}, ${emp.position}, ${emp.department}, принят ${emp.hireDate}`
                        };
                        
                        HRStorage.AddValue(emp.id, employeeInfo);
                    }
                    
                    console.log(`✅ Загружено ${data.length} сотрудников из data/employees.json`);
                    console.log('\n' + HRStorage.getAllInfo());
                    setLastAction('Загрузка из JSON');
                    
                } catch (e) {
                    console.error('❌ Ошибка парсинга JSON:', e);
                }
            } else {
                console.error(`❌ Ошибка загрузки JSON: HTTP ${xhr.status}`);
            }
        }
    };
    
    xhr.onerror = function() {
        console.error('❌ Ошибка сети при загрузке JSON');
    };
    
    xhr.send();
}

function resetStorage() {
    console.clear();
    console.log('=== СБРОС ХРАНИЛИЩА ===');
    HRStorage.Reset();
    console.log(HRStorage.getAllInfo());
    setLastAction('Очистка хранилища');
}

function displayJsonTable(data) {
    const container = document.getElementById('json-table-container');
    if (!container) return;
    
    if (!data || data.length === 0) {
        container.innerHTML = '<p class="no-data">📭 Нет данных для отображения</p>';
        return;
    }
    
    let html = '<h3 style="color: #800020; margin-bottom: 15px;">📊 Данные из JSON-файла (сотрудники)</h3>';
    html += '<div class="table-responsive">';
    html += '<table class="json-table">';
    html += '<thead><tr>';
    html += '<th>Табельный номер</th>';
    html += '<th>ФИО</th>';
    html += '<th>Должность</th>';
    html += '<th>Отдел</th>';
    html += '<th>Дата приема</th>';
    html += '</tr></thead><tbody>';
    
    for (let i = 0; i < data.length; i++) {
        const emp = data[i];
        html += '<tr>';
        html += `<td><strong>${emp.id}</strong></td>`;
        html += `<td>${emp.fullName}</td>`;
        html += `<td>${emp.position}</td>`;
        html += `<td><span class="department-badge">${emp.department}</span></td>`;
        html += `<td>${emp.hireDate}</td>`;
        html += '</tr>';
    }
    
    html += '</tbody></table>';
    html += '</div>';
    
    html += '<div style="margin-top: 15px; padding: 10px; background: #f5e8ef; border-radius: 8px;">';
    html += `<strong>Всего сотрудников:</strong> ${data.length} | `;
    
    const departments = {};
    data.forEach(emp => departments[emp.department] = (departments[emp.department] || 0) + 1);
    html += `<strong>Отделов:</strong> ${Object.keys(departments).length}`;
    html += '</div>';
    
    container.innerHTML = html;
}

function loadJsonData() {
    console.clear();
    console.log('=== ЗАГРУЗКА ДАННЫХ ИЗ JSON-ФАЙЛА (ЛОКАЛЬНО) ===');
    
    const container = document.getElementById('json-table-container');
    if (container) {
        container.innerHTML = '<div class="loading">⏳ Загрузка данных из data/employees.json...</div>';
    }
    
    const xhr = new XMLHttpRequest();
    xhr.open('GET', 'data/employees.json', true);
    xhr.timeout = 5000;
    
    xhr.onreadystatechange = function() {
        if (xhr.readyState === 4) {
            if (xhr.status === 200) {
                try {
                    const data = JSON.parse(xhr.responseText);
                    console.log(`✅ Данные загружены успешно из локального файла. Найдено ${data.length} записей.`);
                    console.log('📋 Путь к файлу: public/data/employees.json');
                    displayJsonTable(data);
                    console.log('📊 Таблица сотрудников отображена на странице');
                } catch (e) {
                    console.error('❌ Ошибка парсинга JSON:', e);
                    if (container) {
                        container.innerHTML = '<div class="error">❌ Ошибка обработки JSON файла</div>';
                    }
                }
            } else if (xhr.status === 404) {
                console.error('❌ Файл не найден: data/employees.json');
                if (container) {
                    container.innerHTML = '<div class="error">❌ Файл employees.json не найден в папке data</div>';
                }
            } else {
                console.error(`❌ Ошибка загрузки: HTTP ${xhr.status}`);
                if (container) {
                    container.innerHTML = `<div class="error">❌ Ошибка загрузки файла: ${xhr.status}</div>`;
                }
            }
        }
    };
    
    xhr.onerror = function() {
        console.error('❌ Сетевая ошибка при загрузке JSON');
        if (container) {
            container.innerHTML = '<div class="error">❌ Ошибка сети. Проверьте наличие файла.</div>';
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