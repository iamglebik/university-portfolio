const express = require('express');
const path = require('path');
const bodyParser = require('body-parser');
const fs = require('fs');

const app = express();
const PORT = 3000;

// Middleware
app.use(bodyParser.json());
app.use(express.static(path.join(__dirname, 'public')));

// Логирование запросов
app.use((req, res, next) => {
    console.log(`${req.method} ${req.url}`);
    next();
});

// Путь к базе данных
const dbPath = path.join(__dirname, 'db.json');

// Функция чтения сотрудников
function readEmployees() {
    try {
        if (!fs.existsSync(dbPath)) {
            console.log('db.json не найден, создаю новый...');
            const defaultData = { employees: [] };
            fs.writeFileSync(dbPath, JSON.stringify(defaultData, null, 2));
            return [];
        }
        const data = fs.readFileSync(dbPath, 'utf8');
        const json = JSON.parse(data);
        return json.employees || [];
    } catch (error) {
        console.error('Ошибка чтения db.json:', error);
        return [];
    }
}

// Функция записи сотрудников
function writeEmployees(employees) {
    const data = JSON.stringify({ employees: employees }, null, 2);
    fs.writeFileSync(dbPath, data, 'utf8');
    console.log(`Сохранено ${employees.length} сотрудников`);
}

// API endpoints
app.get('/api/employees', (req, res) => {
    console.log('GET /api/employees');
    const employees = readEmployees();
    console.log(`Отправлено ${employees.length} сотрудников`);
    res.json(employees);
});

app.get('/api/employees/:id', (req, res) => {
    const employees = readEmployees();
    const employee = employees.find(e => e.id === req.params.id);
    if (employee) {
        res.json(employee);
    } else {
        res.status(404).json({ error: 'Сотрудник не найден' });
    }
});

app.post('/api/employees', (req, res) => {
    const employees = readEmployees();
    const newEmployee = req.body;
    
    const existing = employees.find(e => e.id === newEmployee.id);
    if (existing) {
        res.status(400).json({ error: 'Сотрудник с таким табельным номером уже существует' });
        return;
    }
    
    employees.push(newEmployee);
    writeEmployees(employees);
    res.status(201).json(newEmployee);
});

app.put('/api/employees/:id', (req, res) => {
    const employees = readEmployees();
    const index = employees.findIndex(e => e.id === req.params.id);
    
    if (index !== -1) {
        employees[index] = { ...req.body, id: req.params.id };
        writeEmployees(employees);
        res.json(employees[index]);
    } else {
        res.status(404).json({ error: 'Сотрудник не найден' });
    }
});

app.delete('/api/employees/:id', (req, res) => {
    const employees = readEmployees();
    const index = employees.findIndex(e => e.id === req.params.id);
    
    if (index !== -1) {
        const deleted = employees.splice(index, 1);
        writeEmployees(employees);
        res.json({ message: 'Сотрудник удален', employee: deleted[0] });
    } else {
        res.status(404).json({ error: 'Сотрудник не найден' });
    }
});

// Отдача HTML
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

app.listen(PORT, () => {
    console.log(`\n✅ Сервер запущен на http://localhost:${PORT}`);
    console.log(`📋 API: http://localhost:${PORT}/api/employees`);
    console.log(`📁 Папка public: ${path.join(__dirname, 'public')}`);
    console.log(`💾 База данных: ${dbPath}\n`);
});