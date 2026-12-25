class TLocalStorage {
    constructor(prefix = 'hr_') {
       this.prefix = prefix;
       this.storage = window.localStorage;
    }
    
    setItem(key, value) {
        try {
            const storageKey = this.prefix + key;
            const stringValue = typeof value === 'object' ? JSON.stringify(value) : String(value);
            this.storage.setItem(storageKey, stringValue);
            return true;
        } catch (e) {
            return false;
        }
    }
    
    getItem(key) {
        try {
            const storageKey = this.prefix + key;
            const value = this.storage.getItem(storageKey);
            if (value) {
                try {
                    return JSON.parse(value);
                } catch (e) {
                    return value;
                }
            }
            return null;
        } catch (e) {
            return null;
        }
    }
    
    removeItem(key) {
        try {
            const storageKey = this.prefix + key;
            this.storage.removeItem(storageKey);
            return true;
        } catch (e) {
            return false;
        }
    }
    
    getAllKeys() {
        const keys = [];
        for (let i = 0; i < this.storage.length; i++) {
            const key = this.storage.key(i);
            if (key.startsWith(this.prefix)) {
                keys.push(key.substring(this.prefix.length));
            }
        }
        return keys;
    }
    
    getAllItems() {
        const items = {};
        const keys = this.getAllKeys();
        keys.forEach(key => {
            items[key] = this.getItem(key);
        });
        return items;
    }
    
    clear() {
        const keys = this.getAllKeys();
        keys.forEach(key => {
            this.storage.removeItem(this.prefix + key);
        });
        return keys.length;
    }
    
    getSize() {
        let total = 0;
        for (let i = 0; i < this.storage.length; i++) {
            const key = this.storage.key(i);
            const value = this.storage.getItem(key);
            total += (key.length + (value ? value.length : 0)) * 2;
        }
        return total;
    }
}