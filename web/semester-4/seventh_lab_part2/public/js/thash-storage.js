class THashStorage {
    constructor() {
        this.hash = {};
    }
    
    Reset() {
        this.hash = {};
        console.log('🔄 Хранилище очищено (Reset)');
        return true;
    }
    
    AddValue(key, value) {
        if (key && typeof key === 'string' && key.trim() !== '') {
            this.hash[key] = value;
            console.log(`✅ Добавлен/обновлен ключ: "${key}"`);
            return true;
        } else {
            console.log('❌ Ошибка: ключ должен быть непустой строкой');
            return false;
        }
    }
    
    GetValue(key) {
        if (this.hash.hasOwnProperty(key)) {
            return this.hash[key];
        }
        return undefined;
    }
    
    DeleteValue(key) {
        if (this.hash.hasOwnProperty(key)) {
            delete this.hash[key];
            console.log(`✅ Удален ключ: "${key}"`);
            return true;
        } else {
            console.log(`❌ Ключ "${key}" не найден`);
            return false;
        }
    }
    
    GetKeys() {
        return Object.keys(this.hash);
    }
    
    Count() {
        return Object.keys(this.hash).length;
    }
    
    getAllInfo() {
        let result = '';
        for (let key in this.hash) {
            if (this.hash.hasOwnProperty(key)) {
                const value = this.hash[key];
                if (typeof value === 'object' && value !== null) {
                    result += `📌 Табельный номер: ${key} | ${value.fio || 'Нет ФИО'}, ${value.position || 'Нет должности'}, принят ${value.hireDate || 'Нет даты'}\n`;
                } else {
                    result += `📌 Табельный номер: ${key} | Информация: ${value}\n`;
                }
            }
        }
        return result || '📭 В базе данных нет сотрудников.';
    }
}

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