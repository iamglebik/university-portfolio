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
        }
    }
    
    function renderHomePage() {
        var content = document.getElementById('app-content');
        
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
        html += '<button class="btn" onclick="appNavigate(\'employees\')">Перейти к списку сотрудников →</button>';
        html += '</div>';
        
        content.innerHTML = html;
    }
    
    function renderEmployeesPage() {
        var content = document.getElementById('app-content');
        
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
        html += '<th>Табельный номер</th>';
        html += '<th>ФИО</th>';
        html += '<th>Должность</th>';
        html += '<th>Отдел</th>';
        html += '<th>Дата приема</th>';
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
        html += '<button class="btn" onclick="appNavigate(\'home\')">← На главную</button>';
        html += '</div>';
        
        content.innerHTML = html;
    }
    
    function loadEmployeesData() {
        isLoading = true;
        
        renderEmployeesPage();
        
        var xhr = new XMLHttpRequest();
        xhr.open('GET', 'data/employees.json', true);
        xhr.timeout = 5000;
        
        xhr.onreadystatechange = function() {
            if (xhr.readyState === 4) {
                isLoading = false;
                
                if (xhr.status === 200) {
                    try {
                        employeesData = JSON.parse(xhr.responseText);
                        if (currentPage === 'employees') {
                            renderEmployeesPage();
                        }
                    } catch (e) {
                        console.error('JSON parse error:', e);
                        if (currentPage === 'employees') {
                            var content = document.getElementById('app-content');
                            content.innerHTML = '<div class="error">❌ Ошибка обработки данных</div>';
                        }
                    }
                } else {
                    console.error('HTTP error:', xhr.status);
                    if (currentPage === 'employees') {
                        var content = document.getElementById('app-content');
                        content.innerHTML = '<div class="error">❌ Ошибка загрузки данных. Статус: ' + xhr.status + '</div>';
                    }
                }
            }
        };
        
        xhr.onerror = function() {
            isLoading = false;
            console.error('Network error');
            if (currentPage === 'employees') {
                var content = document.getElementById('app-content');
                content.innerHTML = '<div class="error">❌ Ошибка сети. Проверьте подключение.</div>';
            }
        };
        
        xhr.ontimeout = function() {
            isLoading = false;
            console.error('Timeout error');
            if (currentPage === 'employees') {
                var content = document.getElementById('app-content');
                content.innerHTML = '<div class="error">❌ Превышено время ожидания ответа от сервера</div>';
            }
        };
        
        xhr.send();
    }
    
    function handleHashChange() {
        var hash = window.location.hash;
        if (hash === '#employees') {
            if (currentPage !== 'employees') {
                navigate('employees');
            }
        } else if (hash === '#home' || hash === '') {
            if (currentPage !== 'home') {
                navigate('home');
            }
        } else {
            navigate('home');
        }
    }
    
    window.appNavigate = function(page) {
        navigate(page);
    };
    
    document.addEventListener('DOMContentLoaded', function() {
        var hash = window.location.hash;
        
        if (hash === '#employees') {
            currentPage = 'employees';
            renderEmployeesPage();
            if (!employeesData && !isLoading) {
                loadEmployeesData();
            }
        } else {
            navigate('home');
            if (!employeesData && !isLoading) {
                loadEmployeesData();
            }
        }
        
        window.addEventListener('hashchange', handleHashChange);
    });
})();