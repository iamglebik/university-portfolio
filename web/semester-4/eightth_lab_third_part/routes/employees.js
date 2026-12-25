const express = require('express');
const fs = require('fs');
const path = require('path');
const router = express.Router();

const dbPath = path.join(__dirname, '..', 'db.json');

function readEmployees() {
    const data = fs.readFileSync(dbPath, 'utf8');
    const json = JSON.parse(data);
    return json.employees;
}

function writeEmployees(employees) {
    const data = JSON.stringify({ employees: employees }, null, 2);
    fs.writeFileSync(dbPath, data, 'utf8');
}

router.get('/', (req, res) => {
    const employees = readEmployees();
    res.json(employees);
});

router.get('/:id', (req, res) => {
    const employees = readEmployees();
    const employee = employees.find(e => e.id === req.params.id);
    if (employee) {
        res.json(employee);
    } else {
        res.status(404).json({ error: 'Сотрудник не найден' });
    }
});

router.post('/', (req, res) => {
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

router.put('/:id', (req, res) => {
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

router.delete('/:id', (req, res) => {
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

module.exports = router;