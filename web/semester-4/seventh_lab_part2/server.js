const express = require('express');
const path = require('path');
const app = express();
const PORT = 3000;

app.use(express.static(path.join(__dirname, 'public')));

app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

app.get('/download/employees', (req, res) => {
    const filePath = path.join(__dirname, 'public', 'data', 'employees.json');
    res.download(filePath, 'employees.json', (err) => {
        if (err) {
            console.error('Ошибка при скачивании файла:', err);
            res.status(500).send('Ошибка при скачивании файла');
        }
    });
});

app.listen(PORT, () => {
    console.log(`✅ Сервер Express запущен на http://localhost:${PORT}`);
    console.log(`📄 Главная страница: http://localhost:${PORT}/`);
    console.log(`⬇️ Скачать JSON: http://localhost:${PORT}/download/employees`);
});