const hrStorage = new TLocalStorage('hr_employee_');

function showMessage(text, type = 'success') {
    const messageDiv = document.getElementById('message');
    messageDiv.textContent = text;
    messageDiv.className = `message ${type}`;
    messageDiv.style.display = 'block';
    setTimeout(() => {
        messageDiv.style.display = 'none';
    }, 3000);
}

function saveToStorage() {
    const key = document.getElementById('storageKey').value.trim();
    const valueStr = document.getElementById('storageValue').value.trim();
    
    if (!key) {
        showMessage('Введите ключ (табельный номер)', 'error');
        return;
    }
    
    if (!valueStr) {
        showMessage('Введите данные', 'error');
        return;
    }
    
    try {
        let value;
        try {
            value = JSON.parse(valueStr);
        } catch (e) {
            value = valueStr;
        }
        
        if (hrStorage.setItem(key, value)) {
            showMessage(`Запись "${key}" успешно сохранена`);
            document.getElementById('storageKey').value = '';
            document.getElementById('storageValue').value = '';
            showAllStorage();
        } else {
            showMessage('Ошибка при сохранении', 'error');
        }
    } catch (e) {
        showMessage('Ошибка: ' + e.message, 'error');
    }
}

function loadFromStorage() {
    const key = document.getElementById('storageKey').value.trim();
    
    if (!key) {
        showMessage('Введите ключ для загрузки', 'error');
        return;
    }
    
    const value = hrStorage.getItem(key);
    if (value !== null) {
        document.getElementById('storageValue').value = JSON.stringify(value, null, 2);
        showMessage(`Запись "${key}" загружена`);
    } else {
        showMessage(`Запись с ключом "${key}" не найдена`, 'error');
    }
}

function deleteFromStorage() {
    const key = document.getElementById('storageKey').value.trim();
    
    if (!key) {
        showMessage('Введите ключ для удаления', 'error');
        return;
    }
    
    if (hrStorage.removeItem(key)) {
        showMessage(`Запись "${key}" удалена`);
        document.getElementById('storageKey').value = '';
        document.getElementById('storageValue').value = '';
        showAllStorage();
    } else {
        showMessage(`Ошибка при удалении записи "${key}"`, 'error');
    }
}

function clearForm() {
    document.getElementById('storageKey').value = '';
    document.getElementById('storageValue').value = '';
    showMessage('Форма очищена');
}

function showAllStorage() {
    const items = hrStorage.getAllItems();
    const keys = Object.keys(items);
    const storageList = document.getElementById('storageList');
    
    if (keys.length === 0) {
        storageList.innerHTML = '<p style="color: #999;">Нет сохраненных записей</p>';
        return;
    }
    
    let html = '';
    keys.forEach(key => {
        const value = items[key];
        let valuePreview = '';
        if (typeof value === 'object') {
            valuePreview = JSON.stringify(value);
            if (valuePreview.length > 100) {
                valuePreview = valuePreview.substring(0, 100) + '...';
            }
        } else {
            valuePreview = String(value);
            if (valuePreview.length > 100) {
                valuePreview = valuePreview.substring(0, 100) + '...';
            }
        }
        html += `
            <div class="storage-item" onclick="loadKey('${key}')">
                <div class="key">📌 ${key}</div>
                <div class="value">${valuePreview}</div>
            </div>
        `;
    });
    storageList.innerHTML = html;
    showMessage(`Загружено ${keys.length} записей`);
}

function loadKey(key) {
    document.getElementById('storageKey').value = key;
    loadFromStorage();
}

function clearAllStorage() {
    if (confirm('Вы уверены, что хотите очистить всё хранилище?')) {
        const count = hrStorage.clear();
        showMessage(`Очищено ${count} записей`);
        showAllStorage();
    }
}

function getStorageSize() {
    const size = hrStorage.getSize();
    if (size > 1024 * 1024) {
        showMessage(`Размер хранилища: ${(size / (1024 * 1024)).toFixed(2)} MB`);
    } else if (size > 1024) {
        showMessage(`Размер хранилища: ${(size / 1024).toFixed(2)} KB`);
    } else {
        showMessage(`Размер хранилища: ${size} байт`);
    }
}