import './style.css';
import { ajax } from 'rxjs/ajax';
import { map, switchMap, debounceTime, distinctUntilChanged, filter, tap, share, mergeMap } from 'rxjs/operators';
import { fromEvent, combineLatest, BehaviorSubject, Subject, from, of, merge } from 'rxjs';

const API_URL = '/api/employees';

let currentPageNum = 1;
let itemsPerPage = 5;
let currentSort = 'id';
let currentSortOrder = 'asc';
let currentPage = 'list';

const refreshSubject = new BehaviorSubject(null);
const searchSubject = new BehaviorSubject('');
const sortSubject = new BehaviorSubject({ field: 'id', order: 'asc' });
const pageSubject = new BehaviorSubject(1);
const perPageSubject = new BehaviorSubject(5);
const deleteAction$ = new Subject();
const editNavigateSubject = new Subject();

const items$ = refreshSubject.pipe(
    switchMap(() => ajax.getJSON(API_URL)),
    share()
);

function escapeHtml(str) {
    if (!str) return '';
    return str.replace(/[&<>]/g, function(m) {
        if (m === '&') return '&amp;';
        if (m === '<') return '&lt;';
        if (m === '>') return '&gt;';
        return m;
    });
}

function renderSortIcon(column) {
    if (currentSort !== column) return '↕️';
    return currentSortOrder === 'asc' ? '↑' : '↓';
}

function filterItems(items) {
    const term = searchSubject.value;
    if (!term || !term.trim()) {
        return [...items];
    }
    const searchLower = term.toLowerCase().trim();
    return items.filter(emp => 
        emp.fullName.toLowerCase().includes(searchLower) ||
        emp.id.toLowerCase().includes(searchLower) ||
        emp.position.toLowerCase().includes(searchLower) ||
        emp.department.toLowerCase().includes(searchLower)
    );
}

function sortItems(data) {
    const sorted = [...data];
    sorted.sort((a, b) => {
        let valA = a[currentSort];
        let valB = b[currentSort];
        
        if (typeof valA === 'string') {
            valA = valA.toLowerCase();
            valB = valB.toLowerCase();
        }
        
        if (valA < valB) return currentSortOrder === 'asc' ? -1 : 1;
        if (valA > valB) return currentSortOrder === 'asc' ? 1 : -1;
        return 0;
    });
    return sorted;
}

function paginateData(data) {
    const start = (currentPageNum - 1) * itemsPerPage;
    const end = start + itemsPerPage;
    return {
        items: data.slice(start, end),
        total: data.length,
        totalPages: Math.ceil(data.length / itemsPerPage)
    };
}

function createEmployeeRow$(emp) {
    const rowHtml = `
        <tr id="row-${emp.id}">
            <td><strong>${escapeHtml(emp.id)}</strong></td>
            <td>${escapeHtml(emp.fullName)}</td>
            <td>${escapeHtml(emp.position)}</td>
            <td><span class="department-badge">${escapeHtml(emp.department)}</span></td>
            <td>${escapeHtml(emp.hireDate)}</td>
            <td class="actions">
                <button class="btn-edit edit-btn" data-id="${emp.id}">✏️ Ред</button>
                <button class="btn-delete delete-btn" data-id="${emp.id}">🗑️ Удал</button>
            </td>
        </tr>
    `;
    
    const rowElement = document.createElement('tr');
    rowElement.innerHTML = rowHtml;
    
    return of(rowElement);
}

function renderTableBodyReactive(employees) {
    const tbody = document.getElementById('table-body');
    if (!tbody) return;

    tbody.innerHTML = '';
    
    if (employees.length === 0) {
        const emptyRow = document.createElement('tr');
        emptyRow.innerHTML = '<td colspan="6" style="text-align:center;">📭 Нет данных для отображения</td>';
        tbody.appendChild(emptyRow);
        return;
    }
    
    from(employees).pipe(
        mergeMap(emp => createEmployeeRow$(emp)),
        map(rowElement => {
            tbody.appendChild(rowElement);
            return rowElement;
        })
    ).subscribe({
        complete: () => {
            setupRowObservables();
        }
    });
}

function setupRowObservables() {
    document.querySelectorAll('.edit-btn').forEach(btn => {
        fromEvent(btn, 'click').pipe(
            map(e => e.target.dataset.id)
        ).subscribe(id => {
            history.pushState(null, null, `#edit/${id}`);
            currentPage = 'edit';
            updateActiveNav();
            renderEditPage(id);
        });
    });

    document.querySelectorAll('.delete-btn').forEach(btn => {
        fromEvent(btn, 'click').pipe(
            map(e => e.target.dataset.id)
        ).subscribe(id => {
            deleteAction$.next(id);
        });
    });
}

function renderPaginationReactive(totalPages) {
    const paginationContainer = document.getElementById('pagination-container');
    if (!paginationContainer) return;

    if (totalPages <= 1) {
        paginationContainer.innerHTML = '';
        return;
    }
    
    const pageButtons = [];
    
    pageButtons.push({ text: '⏮️', id: 'pageFirst', page: 1, disabled: currentPageNum === 1 });
    pageButtons.push({ text: '◀', id: 'pagePrev', page: currentPageNum - 1, disabled: currentPageNum === 1 });
    
    let startPage = Math.max(1, currentPageNum - 2);
    let endPage = Math.min(totalPages, currentPageNum + 2);
    
    if (startPage > 1) {
        pageButtons.push({ text: '1', page: 1 });
        if (startPage > 2) pageButtons.push({ text: '...', disabled: true });
    }
    
    for (let i = startPage; i <= endPage; i++) {
        pageButtons.push({ text: String(i), page: i, active: i === currentPageNum });
    }
    
    if (endPage < totalPages) {
        if (endPage < totalPages - 1) pageButtons.push({ text: '...', disabled: true });
        pageButtons.push({ text: String(totalPages), page: totalPages });
    }
    
    pageButtons.push({ text: '▶', id: 'pageNext', page: currentPageNum + 1, disabled: currentPageNum === totalPages });
    pageButtons.push({ text: '⏩', id: 'pageLast', page: totalPages, disabled: currentPageNum === totalPages });
    
    paginationContainer.innerHTML = '<div class="pagination"></div>';
    const paginationDiv = paginationContainer.querySelector('.pagination');
    
    from(pageButtons).pipe(
        map(btnConfig => {
            const btn = document.createElement('button');
            btn.className = 'page-btn';
            if (btnConfig.page && !btnConfig.disabled) btn.classList.add('page-num');
            if (btnConfig.active) btn.classList.add('active');
            if (btnConfig.id) btn.id = btnConfig.id;
            if (btnConfig.disabled) btn.disabled = true;
            if (btnConfig.page) btn.dataset.page = btnConfig.page;
            btn.textContent = btnConfig.text;
            return btn;
        }),
        mergeMap(btnElement => {
            paginationDiv.appendChild(btnElement);
            
            if (btnElement.classList.contains('page-num') && !btnElement.disabled) {
                return fromEvent(btnElement, 'click').pipe(
                    map(e => parseInt(e.target.dataset.page))
                );
            }
            if (btnElement.id === 'pageFirst') {
                return fromEvent(btnElement, 'click').pipe(map(() => 1));
            }
            if (btnElement.id === 'pagePrev') {
                return fromEvent(btnElement, 'click').pipe(map(() => Math.max(1, currentPageNum - 1)));
            }
            if (btnElement.id === 'pageNext') {
                return fromEvent(btnElement, 'click').pipe(map(() => currentPageNum + 1));
            }
            if (btnElement.id === 'pageLast') {
                return fromEvent(btnElement, 'click').pipe(map(() => totalPages));
            }
            return of(null);
        }),
        filter(page => page !== null)
    ).subscribe(page => {
        currentPageNum = page;
        pageSubject.next(page);
        updateHash();
    });
}

function renderStatsReactive(total, filtered) {
    const statsContainer = document.getElementById('stats-container');
    if (!statsContainer) return;
    
    statsContainer.innerHTML = `
        <div class="stats-info">
            Найдено: ${filtered} из ${total}
        </div>
    `;
}

function showMessage(text, type) {
    const messageDiv = document.getElementById('message');
    if (messageDiv) {
        messageDiv.textContent = text;
        messageDiv.className = `message ${type}`;
        messageDiv.style.display = 'block';
        setTimeout(() => {
            messageDiv.style.display = 'none';
        }, 3000);
    }
}

function renderListPage(items) {
    const content = document.getElementById('app-content');
    if (!content) return;

    let filtered = filterItems(items);
    let sorted = sortItems(filtered);
    let paginated = paginateData(sorted);

    let html = `
        <div class="employees-page">
            <h2>👥 Список сотрудников</h2>
            
            <div class="search-bar">
                <input type="text" id="searchInput" placeholder="🔍 Поиск по ФИО, табельному номеру, должности или отделу..." value="${escapeHtml(searchSubject.value)}">
                <button class="btn-search" id="searchBtn">Найти</button>
                <button class="btn-clear" id="clearSearchBtn">Сброс</button>
            </div>
            
            <div class="controls-bar">
                <div class="per-page-selector">
                    <span>Показывать:</span>
                    <select id="perPageSelect">
                        <option value="5" ${itemsPerPage === 5 ? 'selected' : ''}>5</option>
                        <option value="10" ${itemsPerPage === 10 ? 'selected' : ''}>10</option>
                        <option value="20" ${itemsPerPage === 20 ? 'selected' : ''}>20</option>
                        <option value="50" ${itemsPerPage === 50 ? 'selected' : ''}>50</option>
                    </select>
                    <span>записей</span>
                </div>
                <div id="stats-container"></div>
            </div>
            
            <div id="message" class="message" style="display:none;"></div>
            
            <div class="table-responsive">
                <table class="employee-table">
                    <thead>
                        <tr>
                            <th class="sortable" data-sort="id">Табельный номер ${renderSortIcon('id')}</th>
                            <th class="sortable" data-sort="fullName">ФИО ${renderSortIcon('fullName')}</th>
                            <th class="sortable" data-sort="position">Должность ${renderSortIcon('position')}</th>
                            <th class="sortable" data-sort="department">Отдел ${renderSortIcon('department')}</th>
                            <th class="sortable" data-sort="hireDate">Дата приема ${renderSortIcon('hireDate')}</th>
                            <th>Действия</th>
                        </tr>
                    </thead>
                    <tbody id="table-body">
                    </tbody>
                </table>
            </div>
            
            <div class="pagination-info">
                Страница ${currentPageNum} из ${paginated.totalPages} | 
                Всего записей: ${paginated.total}
            </div>
            <div id="pagination-container"></div>
            
            <button class="btn" id="navigateToAddBtn" style="margin-top: 20px;">➕ Добавить сотрудника</button>
        </div>
    `;

    content.innerHTML = html;

    renderStatsReactive(items.length, filtered.length);
    renderTableBodyReactive(paginated.items);
    renderPaginationReactive(paginated.totalPages);
    setupControlsObservables();
    
    const navigateToAddBtn = document.getElementById('navigateToAddBtn');
    if (navigateToAddBtn) {
        fromEvent(navigateToAddBtn, 'click').subscribe(() => {
            history.pushState(null, null, '#add');
            currentPage = 'add';
            updateActiveNav();
            renderAddPage();
        });
    }
    
    updateHash();
}

function setupControlsObservables() {
    const searchInput = document.getElementById('searchInput');
    const searchBtn = document.getElementById('searchBtn');
    const clearSearchBtn = document.getElementById('clearSearchBtn');
    const perPageSelect = document.getElementById('perPageSelect');

    if (searchInput) {
        fromEvent(searchInput, 'keydown').pipe(
            filter(e => e.key === 'Enter')
        ).subscribe(() => {
            searchSubject.next(searchInput.value);
            currentPageNum = 1;
            pageSubject.next(1);
            updateHash();
        });
    }

    if (searchBtn) {
        fromEvent(searchBtn, 'click').subscribe(() => {
            const input = document.getElementById('searchInput');
            if (input) {
                searchSubject.next(input.value);
                currentPageNum = 1;
                pageSubject.next(1);
                updateHash();
            }
        });
    }

    if (clearSearchBtn) {
        fromEvent(clearSearchBtn, 'click').subscribe(() => {
            searchSubject.next('');
            currentPageNum = 1;
            pageSubject.next(1);
            updateHash();
        });
    }

    if (perPageSelect) {
        fromEvent(perPageSelect, 'change').pipe(
            map(e => parseInt(e.target.value))
        ).subscribe(value => {
            perPageSubject.next(value);
            currentPageNum = 1;
            pageSubject.next(1);
            updateHash();
        });
    }

    document.querySelectorAll('.sortable').forEach(th => {
        fromEvent(th, 'click').pipe(
            map(e => e.target.dataset.sort)
        ).subscribe(field => {
            if (currentSort === field) {
                currentSortOrder = currentSortOrder === 'asc' ? 'desc' : 'asc';
            } else {
                currentSort = field;
                currentSortOrder = 'asc';
            }
            sortSubject.next({ field: currentSort, order: currentSortOrder });
            currentPageNum = 1;
            pageSubject.next(1);
            updateHash();
        });
    });
}

function updateHash() {
    let hash = '';
    
    if (currentPage === 'add') {
        hash = '#add';
    } else if (currentPage === 'list') {
        const params = [];
        if (searchSubject.value) params.push(`search=${encodeURIComponent(searchSubject.value)}`);
        if (currentSort !== 'fullName') params.push(`sort=${currentSort}`);
        if (currentSortOrder !== 'asc') params.push(`order=${currentSortOrder}`);
        if (currentPageNum > 1) params.push(`page=${currentPageNum}`);
        if (itemsPerPage !== 5) params.push(`perPage=${itemsPerPage}`);
        hash = params.length > 0 ? `#list?${params.join('&')}` : '#list';
    }
    
    if (window.location.hash !== hash) {
        history.replaceState(null, null, hash);
    }
}

function loadStateFromHash() {
    const hash = window.location.hash;
    
    if (!hash || hash === '#list' || (hash.startsWith('#list') && !hash.includes('?'))) {
        searchSubject.next('');
        currentSort = 'id';
        currentSortOrder = 'asc';
        sortSubject.next({ field: 'id', order: 'asc' });
        currentPageNum = 1;
        pageSubject.next(1);
        itemsPerPage = 5;
        perPageSubject.next(5);
        currentPage = 'list';
        updateActiveNav();
        refreshSubject.next(null);
    } else if (hash.startsWith('#list?')) {
        const queryString = hash.split('?')[1];
        const params = new URLSearchParams(queryString);
        
        searchSubject.next(params.get('search') || '');
        currentSort = params.get('sort') || 'id';
        currentSortOrder = params.get('order') || 'asc';
        sortSubject.next({ field: currentSort, order: currentSortOrder });
        currentPageNum = parseInt(params.get('page')) || 1;
        pageSubject.next(currentPageNum);
        itemsPerPage = parseInt(params.get('perPage')) || 5;
        perPageSubject.next(itemsPerPage);
        currentPage = 'list';
        updateActiveNav();
        refreshSubject.next(null);
    } else if (hash === '#add') {
        currentPage = 'add';
        updateActiveNav();
        renderAddPage();
    } else if (hash.startsWith('#edit/')) {
        const id = hash.split('/')[1];
        currentPage = 'edit';
        updateActiveNav();
        renderEditPage(id);
    } else {
        currentPage = 'list';
        updateActiveNav();
        refreshSubject.next(null);
    }
}

function renderAddPage() {
    const content = document.getElementById('app-content');
    if (!content) return;

    const html = `
        <div class="add-page">
            <h2>➕ Добавление нового сотрудника</h2>
            <div id="message" class="message" style="display:none;"></div>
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
                        <button type="button" class="btn btn-secondary" id="cancelAddBtn">❌ Отмена</button>
                    </div>
                </form>
            </div>
        </div>
    `;

    content.innerHTML = html;

    const addForm = document.getElementById('addForm');
    const cancelAddBtn = document.getElementById('cancelAddBtn');

    if (addForm) {
        fromEvent(addForm, 'submit').subscribe(e => {
            e.preventDefault();
            
            const newEmployee = {
                id: document.getElementById('id').value.trim(),
                fullName: document.getElementById('fullName').value.trim(),
                position: document.getElementById('position').value.trim(),
                department: document.getElementById('department').value.trim(),
                hireDate: document.getElementById('hireDate').value.trim()
            };

            ajax.post(API_URL, JSON.stringify(newEmployee), { 'Content-Type': 'application/json' }).subscribe({
                next: () => {
                    showMessage('✅ Сотрудник успешно добавлен', 'success');
                    setTimeout(() => goToList(), 1500);
                },
                error: (err) => {
                    showMessage('❌ Ошибка при добавлении', 'error');
                }
            });
        });
    }

    if (cancelAddBtn) {
        fromEvent(cancelAddBtn, 'click').subscribe(() => {
            goToList();
        });
    }
}

function renderEditPage(id) {
    const content = document.getElementById('app-content');
    if (!content) return;

    ajax.getJSON(`${API_URL}/${id}`).subscribe({
        next: (emp) => {
            const html = `
                <div class="edit-page">
                    <h2>✏️ Редактирование сотрудника</h2>
                    <div id="message" class="message" style="display:none;"></div>
                    <div class="form-card">
                        <form id="editForm">
                            <div class="form-group">
                                <label>Табельный номер</label>
                                <input type="text" id="id" value="${escapeHtml(emp.id)}" disabled>
                                <input type="hidden" id="originalId" value="${emp.id}">
                            </div>
                            <div class="form-group">
                                <label>ФИО *</label>
                                <input type="text" id="fullName" value="${escapeHtml(emp.fullName)}" required>
                            </div>
                            <div class="form-group">
                                <label>Должность *</label>
                                <input type="text" id="position" value="${escapeHtml(emp.position)}" required>
                            </div>
                            <div class="form-group">
                                <label>Отдел *</label>
                                <input type="text" id="department" value="${escapeHtml(emp.department)}" required>
                            </div>
                            <div class="form-group">
                                <label>Дата приема *</label>
                                <input type="text" id="hireDate" value="${escapeHtml(emp.hireDate)}" required>
                            </div>
                            <div class="button-group">
                                <button type="submit" class="btn">💾 Сохранить</button>
                                <button type="button" class="btn btn-secondary" id="cancelEditBtn">❌ Отмена</button>
                            </div>
                        </form>
                    </div>
                </div>
            `;

            content.innerHTML = html;

            const editForm = document.getElementById('editForm');
            const cancelEditBtn = document.getElementById('cancelEditBtn');

            if (editForm) {
                fromEvent(editForm, 'submit').subscribe(e => {
                    e.preventDefault();
                    
                    const updatedEmployee = {
                        id: document.getElementById('originalId').value,
                        fullName: document.getElementById('fullName').value.trim(),
                        position: document.getElementById('position').value.trim(),
                        department: document.getElementById('department').value.trim(),
                        hireDate: document.getElementById('hireDate').value.trim()
                    };

                    ajax.put(`${API_URL}/${id}`, JSON.stringify(updatedEmployee), { 'Content-Type': 'application/json' }).subscribe({
                        next: () => {
                            showMessage('✅ Сотрудник успешно обновлен', 'success');
                            setTimeout(() => goToList(), 1500);
                        },
                        error: (err) => {
                            showMessage('❌ Ошибка при обновлении', 'error');
                        }
                    });
                });
            }

            if (cancelEditBtn) {
                fromEvent(cancelEditBtn, 'click').subscribe(() => {
                    goToList();
                });
            }
        },
        error: () => {
            showMessage('❌ Сотрудник не найден', 'error');
            setTimeout(() => goToList(), 1500);
        }
    });
}

deleteAction$.subscribe(id => {
    if (confirm(`Удалить сотрудника с табельным номером ${id}?`)) {
        ajax.delete(`${API_URL}/${id}`).subscribe({
            next: () => {
                refreshSubject.next(null);
            },
            error: () => {
                alert('❌ Ошибка при удалении');
            }
        });
    }
});

const listData$ = combineLatest([items$, searchSubject, sortSubject, pageSubject, perPageSubject]).pipe(
    map(([items, search, sort, page, perPage]) => {
        currentPageNum = page;
        itemsPerPage = perPage;
        currentSort = sort.field;
        currentSortOrder = sort.order;
        return items;
    })
);

listData$.subscribe(items => {
    if (currentPage === 'list') {
        renderListPage(items);
    }
});

editNavigateSubject.subscribe(id => {
    currentPage = 'edit';
    updateActiveNav();
    renderEditPage(id);
});

function goToList() {
    currentPage = 'list';
    updateActiveNav();
    updateHash();
    refreshSubject.next(null);
}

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

document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('.nav-link').forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();
            const page = link.getAttribute('data-page');
            if (page === 'add') {
                history.pushState(null, null, '#add');
                currentPage = 'add';
                updateActiveNav();
                renderAddPage();
            } else {
                goToList();
            }
        });
    });

    window.addEventListener('popstate', () => {
        loadStateFromHash();
    });

    if (!window.location.hash) {
        history.replaceState(null, null, '#list');
    }
    loadStateFromHash();
});