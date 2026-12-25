let employees = {};

function addEmployee(key, value) {
    if (key && key.trim() !== '' && value && value.trim() !== '') {
        employees[key] = value;
        console.log(`Сотрудник с табельным номером "${key}" успешно добавлен.`);
    } else {
        console.log('Ошибка: Табельный номер и информация должны быть заполнены.');
    }
}

function deleteEmployee(key) {
    if (employees.hasOwnProperty(key)) {
        delete employees[key];
        console.log(`Сотрудник с табельным номером "${key}" успешно удален.`);
    } else {
        console.log(`Сотрудник с табельным номером "${key}" не найден.`);
    }
}

function getEmployeeInfo(key) {
    if (employees.hasOwnProperty(key)) {
        return `Табельный номер: ${key} | Информация: ${employees[key]}`;
    } else {
        return `нет информации о сотруднике с табельным номером ${key}`;
    }
}

function listAllEmployees() {
    let result = '';
    let count = 0;
    
    for (let key in employees) {
        if (employees.hasOwnProperty(key)) {
            result += `Табельный номер: ${key} | Информация: ${employees[key]}\n`;
            count++;
        }
    }
    
    if (count === 0) {
        return 'В базе данных нет сотрудников.';
    }
    
    return result;
}