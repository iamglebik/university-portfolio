(function() {
    var currentPage = 'home';
    var employeesData = null;
    var isLoading = false;
    
    function navigate(page) {
        currentPage = page;
        
        var navLinks = document.querySelectorAll('.nav-link');
        for (var i = 0; i < navLinks.length; i++) {
            if (navLinks[i].getAttribute('data-page') === page) {
                navLinks[i].classList.add('active');
            } else {
                navLinks[i].classList.remove('active');
            }
        }
        
        if (page === 'home') {
            renderHomePage();
            window.location.hash = '#home';
        } else if (page === 'employees') {
            renderEmployeesPage();
            window.location.hash = '#employees';
            if (!employeesData && !isLoading) {
                loadEmployeesData();
            }
        } else if (page === 'hr') {
            renderHrPage();
            window.location.hash = '#hr';
        }
    }
    
    function renderHomePage() {
        var content = document.getElementById('app-content');
        if (!content) return;
        
        var totalEmployees = employeesData ? employeesData.length : 0;
        var departments = {};
        if (employeesData) {
            for (var i = 0; i < employeesData.length; i++) {
                var dept = employeesData[i].department;
                if (departments[dept]) {
                    departments[dept]++;
                } else {
                    departments[dept] = 1;
                }
            }
        }
        
        var html = '<div class="home-page">';
        html += '<h2>Добро пожаловать в систему управления персоналом</h2>';
        html += '<p>Отдел кадров — структурное подразделение организации, занимающееся управлением персоналом. Основными задачами отдела кадров являются обеспечение предприятия квалифицированными кадрами, организация кадрового учета и делопроизводства, контроль соблюдения трудового законодательства.</p>';
        html += '<div class="home-stats">';
        html += '<div class="stat-card"><div class="number">' + totalEmployees + '</div><div class="label">Сотрудников</div></div>';
        html += '<div class="stat-card"><div class="number">' + Object.keys(departments).length + '</div><div class="label">Отделов</div></div>';
        html += '</div>';
        html += '<div class="info-box">';
        html += '<h3>📌 Основные функции системы</h3>';
        html += '<ul>';
        html += '<li>Учет личных данных сотрудников</li>';
        html += '<li>Информация о должностях и отделах</li>';
        html += '<li>Контроль кадрового состава</li>';
        html += '<li>Анализ кадровых показателей</li>';
        html += '</ul>';
        html += '</div>';
        html += '<button class="btn" onclick="window.appNavigate(\'employees\')">Перейти к списку сотрудников →</button>';
        html += '</div>';
        
        content.innerHTML = html;
    }
    
    function renderEmployeesPage() {
        var content = document.getElementById('app-content');
        if (!content) return;
        
        if (isLoading) {
            content.innerHTML = '<div class="loading">⏳ Загрузка данных о сотрудниках...</div>';
            return;
        }
        
        if (!employeesData) {
            content.innerHTML = '<div class="loading">📡 Загрузка данных о сотрудниках...</div>';
            return;
        }
        
        var html = '<div class="employees-page">';
        html += '<h2>👥 Список сотрудников</h2>';
        html += '<p>Всего сотрудников: <strong>' + employeesData.length + '</strong></p>';
        html += '<table class="employee-table">';
        html += '<thead><tr>';
        html += '<th>Табельный номер</th><th>ФИО</th><th>Должность</th><th>Отдел</th><th>Дата приема</th>';
        html += '</tr></thead><tbody>';
        
        for (var i = 0; i < employeesData.length; i++) {
            var emp = employeesData[i];
            html += '<tr>';
            html += '<td>' + emp.id + '</td>';
            html += '<td>' + emp.fullName + '</td>';
            html += '<td>' + emp.position + '</td>';
            html += '<td>' + emp.department + '</td>';
            html += '<td>' + emp.hireDate + '</td>';
            html += '</tr>';
        }
        
        html += '</tbody></table>';
        html += '<div class="department-list">';
        var depts = {};
        for (var i = 0; i < employeesData.length; i++) {
            depts[employeesData[i].department] = true;
        }
        for (var dept in depts) {
            html += '<span class="department-tag">' + dept + '</span>';
        }
        html += '</div>';
        html += '<button class="btn" onclick="window.appNavigate(\'home\')">← На главную</button>';
        html += '</div>';
        
        content.innerHTML = html;
    }
    
    function renderHrPage() {
        var content = document.getElementById('app-content');
        if (!content) return;
        
        var html = '<div class="hr-page">';
        html += '<h2>👨‍💼 Управление персоналом (HR-система)</h2>';
        
        html += '<div class="info-section">';
        html += '<h3>📌 Информация о классе THashStorage <span class="oop-badge">ООП</span></h3>';
        html += '<p><strong>Класс:</strong> THashStorage - хранилище ключ-значение</p>';
        html += '<p><strong>Ключ:</strong> Табельный номер сотрудника</p>';
        html += '<p><strong>Значение:</strong> Информация о сотруднике (объект с полями)</p>';
        html += '<p><strong>Публичные методы:</strong> Reset(), AddValue(), GetValue(), DeleteValue(), GetKeys()</p>';
        html += '</div>';
        
        html += '<div style="display: flex; gap: 20px; margin-bottom: 20px; flex-wrap: wrap;">';
        html += '<div class="stat-card" style="flex:1; text-align:center;"><div class="number" id="total-count">0</div><div class="label">Сотрудников в HR</div></div>';
        html += '<div class="stat-card" style="flex:1; text-align:center;"><div id="last-action" style="font-size:1.2rem; font-weight:bold; color:#800020;">—</div><div class="label">Последнее действие</div></div>';
        html += '</div>';
        
        html += '<div class="button-grid">';
        html += '<div class="button-card"><span class="button-icon">➕</span><button onclick="addEmployeeHandler()" class="btn-custom">Добавить сотрудника</button></div>';
        html += '<div class="button-card"><span class="button-icon">🗑️</span><button onclick="deleteEmployeeHandler()" class="btn-custom">Удалить сотрудника</button></div>';
        html += '<div class="button-card"><span class="button-icon">🔍</span><button onclick="getEmployeeHandler()" class="btn-custom">Найти сотрудника</button></div>';
        html += '<div class="button-card"><span class="button-icon">📋</span><button onclick="listAllEmployeesHandler()" class="btn-custom">Весь список</button></div>';
        html += '</div>';
        
        html += '<div style="text-align: center; margin-bottom: 25px;">';
        html += '<button onclick="addSampleData()" class="btn-secondary">📦 Заполнить тестовыми данными</button>';
        html += '<button onclick="resetStorage()" class="btn-secondary btn-reset">🧹 Очистить хранилище</button>';
        html += '</div>';
        
        html += '<div class="console-section">';
        html += '<div class="console-header">';
        html += '<span class="console-dot red"></span><span class="console-dot yellow"></span><span class="console-dot green"></span>';
        html += '<span class="console-title">Консоль системы (ООП версия)</span>';
        html += '</div>';
        html += '<div class="console-content" id="console-placeholder">Система готова к работе. Используется класс THashStorage.</div>';
        html += '</div>';
        
        html += '<div class="json-table-section">';
        html += '<div style="display: flex; gap: 15px; justify-content: center; margin-bottom: 20px; flex-wrap: wrap;">';
        html += '<button onclick="loadJsonData()" class="btn">📂 Загрузить JSON (AJAX) → Таблица</button>';
        html += '<button onclick="downloadJsonFile()" class="btn btn-download">⬇️ Скачать JSON файл</button>';
        html += '</div>';
        html += '<div id="json-table-container"></div>';
        html += '</div>';
        
        html += '</div>';
        
        content.innerHTML = html;
        
        setTimeout(function() {
            if (typeof updateUIStats === 'function') {
                updateUIStats();
            }
            setupConsoleCapture();
        }, 50);
    }
    
    function setupConsoleCapture() {
        var consoleDiv = document.getElementById('console-placeholder');
        if (!consoleDiv) return;
        
        if (!window._originalConsoleLog) {
            window._originalConsoleLog = console.log;
            window._originalConsoleClear = console.clear;
        }
        
        console.log = function() {
            window._originalConsoleLog.apply(console, arguments);
            if (consoleDiv) {
                var message = Array.from(arguments).join(' ');
                var line = document.createElement('div');
                line.textContent = message;
                line.style.marginBottom = '3px';
                line.style.borderBottom = '1px solid #444';
                line.style.paddingBottom = '2px';
                line.style.fontSize = '0.9rem';
                consoleDiv.appendChild(line);
                consoleDiv.scrollTop = consoleDiv.scrollHeight;
            }
        };
        
        console.clear = function() {
            window._originalConsoleClear.apply(console);
            if (consoleDiv) {
                consoleDiv.innerHTML = 'Система готова к работе. Используется класс THashStorage.';
            }
        };
    }
    
    function loadEmployeesData() {
        isLoading = true;
        
        if (currentPage === 'employees') {
            renderEmployeesPage();
        }
        
        var xhr = new XMLHttpRequest();
        xhr.open('GET', 'data/employees.json', true);
        xhr.timeout = 5000;
        
        xhr.onreadystatechange = function() {
            if (xhr.readyState === 4) {
                isLoading = false;
                
                if (xhr.status === 200) {
                    try {
                        employeesData = JSON.parse(xhr.responseText);
                        console.log('✅ Данные сотрудников загружены:', employeesData.length + ' записей');
                        if (currentPage === 'employees') {
                            renderEmployeesPage();
                        }
                        if (currentPage === 'home') {
                            renderHomePage();
                        }
                    } catch (e) {
                        console.error('❌ Ошибка парсинга JSON:', e);
                        if (currentPage === 'employees') {
                            var content = document.getElementById('app-content');
                            if (content) {
                                content.innerHTML = '<div class="error">❌ Ошибка обработки данных</div>';
                            }
                        }
                    }
                } else {
                    console.error('❌ Ошибка HTTP:', xhr.status);
                    if (currentPage === 'employees') {
                        var content = document.getElementById('app-content');
                        if (content) {
                            content.innerHTML = '<div class="error">❌ Ошибка загрузки данных. Статус: ' + xhr.status + '<br>Убедитесь, что сервер запущен (npm start)</div>';
                        }
                    }
                }
            }
        };
        
        xhr.onerror = function() {
            isLoading = false;
            console.error('❌ Сетевая ошибка');
            if (currentPage === 'employees') {
                var content = document.getElementById('app-content');
                if (content) {
                    content.innerHTML = '<div class="error">❌ Ошибка сети. Убедитесь, что сервер запущен (npm start)</div>';
                }
            }
        };
        
        xhr.ontimeout = function() {
            isLoading = false;
            if (currentPage === 'employees') {
                var content = document.getElementById('app-content');
                if (content) {
                    content.innerHTML = '<div class="error">❌ Превышено время ожидания ответа от сервера</div>';
                }
            }
        };
        
        xhr.send();
    }
    
    function handleHashChange() {
        var hash = window.location.hash;
        if (hash === '#employees') {
            if (currentPage !== 'employees') navigate('employees');
        } else if (hash === '#hr') {
            if (currentPage !== 'hr') navigate('hr');
        } else {
            if (currentPage !== 'home') navigate('home');
        }
    }
    
    window.appNavigate = function(page) {
        navigate(page);
    };
    
    document.addEventListener('DOMContentLoaded', function() {
        document.querySelectorAll('.nav-link').forEach(function(link) {
            link.addEventListener('click', function(e) {
                e.preventDefault();
                navigate(this.dataset.page);
            });
        });
        
        var hash = window.location.hash;
        
        if (hash === '#employees') {
            navigate('employees');
            loadEmployeesData();
        } else if (hash === '#hr') {
            navigate('hr');
        } else {
            navigate('home');
            loadEmployeesData();
        }
        
        window.addEventListener('hashchange', handleHashChange);
    });
})();