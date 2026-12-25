(function() {
    let currentPage = 'list';
    let employees = [];

    const API_URL = '/api/employees';

    function showMessage(text, type) {
        const messageDiv = document.getElementById('message');
        if (messageDiv) {
            messageDiv.textContent = text;
            messageDiv.className = `message ${type}`;
            setTimeout(() => {
                messageDiv.style.display = 'none';
            }, 3000);
        }
    }

    async function loadEmployees() {
        try {
            const response = await fetch(API_URL);
            if (!response.ok) throw new Error('Ошибка загрузки');
            employees = await response.json();
            return employees;
        } catch (error) {
            console.error('Ошибка:', error);
            return [];
        }
    }

    async function renderListPage() {
        const content = document.getElementById('app-content');
        if (!content) return;

        await loadEmployees();

        let html = `
            <div class="employees-page">
                <div class="stats-bar">
                    <span class="total-count">👥 Всего сотрудников: ${employees.length}</span>
                    <button class="btn" onclick="refreshList()">🔄 Обновить</button>
                </div>
                <div id="message" class="message"></div>
        `;

        if (employees.length === 0) {
            html += '<div class="loading">📭 Нет данных. Добавьте сотрудников.</div>';
        } else {
            html += `
                <table class="employee-table">
                    <thead>
                        <tr>
                            <th>Табельный номер</th>
                            <th>ФИО</th>
                            <th>Должность</th>
                            <th>Отдел</th>
                            <th>Дата приема</th>
                            <th>Действия</th>
                        </tr>
                    </thead>
                    <tbody>
            `;

            employees.forEach(emp => {
                html += `
                    <tr>
                        <td><strong>${emp.id}</strong></td>
                        <td>${emp.fullName}</td>
                        <td>${emp.position}</td>
                        <td><span class="department-badge">${emp.department}</span></td>
                        <td>${emp.hireDate}</td>
                        <td class="actions">
                            <button class="btn-edit" onclick="editEmployee('${emp.id}')">✏️ Ред</button>
                            <button class="btn-delete" onclick="deleteEmployee('${emp.id}')">🗑️ Удал</button>
                        </td>
                    </tr>
                `;
            });

            html += `
                    </tbody>
                </table>
            `;
        }

        html += `<button class="btn" onclick="navigateTo('add')" style="margin-top: 20px;">➕ Добавить сотрудника</button>`;
        html += `</div>`;

        content.innerHTML = html;
    }

    function renderAddPage() {
        const content = document.getElementById('app-content');
        if (!content) return;

        const html = `
            <div class="add-page">
                <h2>➕ Добавление нового сотрудника</h2>
                <div id="message" class="message"></div>
                <div class="form-card">
                    <form id="addForm">
                        <div class="form-group">
                            <label>Табельный номер *</label>
                            <input type="text" id="id" placeholder="Пример: ТН-009" required>
                        </div>
                        <div class="form-group">
                            <label>ФИО *</label>
                            <input type="text" id="fullName" placeholder="Иванов Иван Иванович" required>
                        </div>
                        <div class="form-group">
                            <label>Должность *</label>
                            <input type="text" id="position" placeholder="Инженер" required>
                        </div>
                        <div class="form-group">
                            <label>Отдел *</label>
                            <input type="text" id="department" placeholder="IT отдел" required>
                        </div>
                        <div class="form-group">
                            <label>Дата приема *</label>
                            <input type="text" id="hireDate" placeholder="ДД.ММ.ГГГГ" required>
                        </div>
                        <div class="button-group">
                            <button type="submit" class="btn">💾 Сохранить</button>
                            <button type="button" class="btn btn-secondary" onclick="navigateTo('list')">❌ Отмена</button>
                        </div>
                    </form>
                </div>
            </div>
        `;

        content.innerHTML = html;

        document.getElementById('addForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            
            const newEmployee = {
                id: document.getElementById('id').value.trim(),
                fullName: document.getElementById('fullName').value.trim(),
                position: document.getElementById('position').value.trim(),
                department: document.getElementById('department').value.trim(),
                hireDate: document.getElementById('hireDate').value.trim()
            };

            try {
                const response = await fetch(API_URL, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(newEmployee)
                });

                if (response.ok) {
                    showMessage('✅ Сотрудник успешно добавлен', 'success');
                    setTimeout(() => navigateTo('list'), 1500);
                } else {
                    const error = await response.json();
                    showMessage('❌ ' + error.error, 'error');
                }
            } catch (error) {
                showMessage('❌ Ошибка при добавлении', 'error');
            }
        });
    }

    async function renderEditPage(id) {
        const content = document.getElementById('app-content');
        if (!content) return;

        try {
            const response = await fetch(`${API_URL}/${id}`);
            if (!response.ok) throw new Error('Сотрудник не найден');
            const emp = await response.json();

            const html = `
                <div class="edit-page">
                    <h2>✏️ Редактирование сотрудника</h2>
                    <div id="message" class="message"></div>
                    <div class="form-card">
                        <form id="editForm">
                            <div class="form-group">
                                <label>Табельный номер</label>
                                <input type="text" id="id" value="${emp.id}" disabled>
                            </div>
                            <div class="form-group">
                                <label>ФИО *</label>
                                <input type="text" id="fullName" value="${emp.fullName}" required>
                            </div>
                            <div class="form-group">
                                <label>Должность *</label>
                                <input type="text" id="position" value="${emp.position}" required>
                            </div>
                            <div class="form-group">
                                <label>Отдел *</label>
                                <input type="text" id="department" value="${emp.department}" required>
                            </div>
                            <div class="form-group">
                                <label>Дата приема *</label>
                                <input type="text" id="hireDate" value="${emp.hireDate}" required>
                            </div>
                            <div class="button-group">
                                <button type="submit" class="btn">💾 Сохранить</button>
                                <button type="button" class="btn btn-secondary" onclick="navigateTo('list')">❌ Отмена</button>
                            </div>
                        </form>
                    </div>
                </div>
            `;

            content.innerHTML = html;

            document.getElementById('editForm').addEventListener('submit', async (e) => {
                e.preventDefault();
                
                const updatedEmployee = {
                    id: id,
                    fullName: document.getElementById('fullName').value.trim(),
                    position: document.getElementById('position').value.trim(),
                    department: document.getElementById('department').value.trim(),
                    hireDate: document.getElementById('hireDate').value.trim()
                };

                try {
                    const response = await fetch(`${API_URL}/${id}`, {
                        method: 'PUT',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify(updatedEmployee)
                    });

                    if (response.ok) {
                        showMessage('✅ Сотрудник успешно обновлен', 'success');
                        setTimeout(() => navigateTo('list'), 1500);
                    } else {
                        showMessage('❌ Ошибка при обновлении', 'error');
                    }
                } catch (error) {
                    showMessage('❌ Ошибка при обновлении', 'error');
                }
            });
        } catch (error) {
            showMessage('❌ Сотрудник не найден', 'error');
            setTimeout(() => navigateTo('list'), 1500);
        }
    }

    window.deleteEmployee = async function(id) {
        if (confirm(`Удалить сотрудника с табельным номером ${id}?`)) {
            try {
                const response = await fetch(`${API_URL}/${id}`, {
                    method: 'DELETE'
                });

                if (response.ok) {
                    showMessage('✅ Сотрудник удален', 'success');
                    renderListPage();
                } else {
                    showMessage('❌ Ошибка при удалении', 'error');
                }
            } catch (error) {
                showMessage('❌ Ошибка при удалении', 'error');
            }
        }
    };

    window.editEmployee = function(id) {
        currentPage = 'edit';
        updateActiveNav();
        renderEditPage(id);
        window.location.hash = '#edit/' + id;
    };

    window.refreshList = function() {
        renderListPage();
    };

    window.navigateTo = function(page) {
        currentPage = page;
        updateActiveNav();
        
        if (page === 'list') {
            renderListPage();
            window.location.hash = '#list';
        } else if (page === 'add') {
            renderAddPage();
            window.location.hash = '#add';
        }
    };

    function updateActiveNav() {
        const navLinks = document.querySelectorAll('.nav-link');
        navLinks.forEach(link => {
            const page = link.getAttribute('data-page');
            if ((currentPage === 'list' && page === 'list') ||
                (currentPage === 'add' && page === 'add')) {
                link.classList.add('active');
            } else {
                link.classList.remove('active');
            }
        });
    }

    function handleHashChange() {
        const hash = window.location.hash;
        if (hash === '#add') {
            if (currentPage !== 'add') navigateTo('add');
        } else if (hash.startsWith('#edit/')) {
            const id = hash.split('/')[1];
            currentPage = 'edit';
            updateActiveNav();
            renderEditPage(id);
        } else {
            if (currentPage !== 'list') navigateTo('list');
        }
    }

    document.addEventListener('DOMContentLoaded', () => {
        document.querySelectorAll('.nav-link').forEach(link => {
            link.addEventListener('click', (e) => {
                e.preventDefault();
                navigateTo(link.getAttribute('data-page'));
            });
        });

        const hash = window.location.hash;
        if (hash === '#add') {
            navigateTo('add');
        } else if (hash.startsWith('#edit/')) {
            const id = hash.split('/')[1];
            currentPage = 'edit';
            updateActiveNav();
            renderEditPage(id);
        } else {
            navigateTo('list');
        }

        window.addEventListener('hashchange', handleHashChange);
    });
})();