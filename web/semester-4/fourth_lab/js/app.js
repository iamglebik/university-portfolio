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

(function setupConsoleCapture() {
    const originalLog = console.log;
    const originalClear = console.clear;
    const consoleDiv = document.getElementById('console-placeholder');
    
    console.log = function() {
        originalLog.apply(console, arguments);
        
        if (!consoleDiv) return;
        
        const message = Array.from(arguments).join(' ');
        const line = document.createElement('div');
        line.textContent = message;
        line.style.marginBottom = '3px';
        line.style.borderBottom = '1px solid #444';
        line.style.paddingBottom = '2px';
        line.style.fontSize = '0.9rem';
        consoleDiv.appendChild(line);
        
        consoleDiv.scrollTop = consoleDiv.scrollHeight;
    };
    
    console.clear = function() {
        originalClear.apply(console);
        if (consoleDiv) {
            consoleDiv.innerHTML = 'Система готова к работе. Используется класс THashStorage.';
        }
    };
    
    console.log('🚀 Система готова к работе. Используется класс THashStorage.');
})();

window.addEventListener('DOMContentLoaded', () => {
    updateUIStats();
});