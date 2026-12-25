function addEmployeeHandler() {
    console.clear();
    console.log('=== ДОБАВЛЕНИЕ НОВОГО СОТРУДНИКА (ООП) ===');
    
    let key = prompt('Введите табельный номер сотрудника (например: ТН-001):', 'ТН-');
    if (key === null) {
        console.log('Операция отменена пользователем.');
        return;
    }
    
    let fio = prompt('Введите ФИО сотрудника:', 'Иванов И.И.');
    if (fio === null) return;
    
    let position = prompt('Введите должность:', 'Инженер');
    if (position === null) return;
    
    let hireDate = prompt('Введите дату приема (ДД.ММ.ГГГГ):', '01.02.2025');
    if (hireDate === null) return;
    
    const employeeInfo = {
        fio: fio,
        position: position,
        hireDate: hireDate,
        fullInfo: `${fio}, ${position}, принят ${hireDate}`
    };
    
    if (HRStorage.AddValue(key, employeeInfo)) {
        setLastAction(`Добавление: ${key}`);
        console.log(`\nТекущий список сотрудников:`);
        console.log(HRStorage.getAllInfo());
    }
}

function deleteEmployeeHandler() {
    console.clear();
    console.log('=== УДАЛЕНИЕ СОТРУДНИКА (ООП) ===');
    
    const keys = HRStorage.GetKeys();
    
    if (keys.length === 0) {
        console.log('В базе данных нет сотрудников для удаления.');
        return;
    }
    
    console.log('Существующие сотрудники:');
    keys.forEach(key => {
        const emp = HRStorage.GetValue(key);
        const empName = emp?.fio || emp?.fullInfo || 'Нет данных';
        console.log(`  - ${key}: ${empName}`);
    });
    
    let key = prompt('Введите табельный номер сотрудника для удаления:', '');
    if (key === null) {
        console.log('Операция отменена пользователем.');
        return;
    }
    
    if (HRStorage.DeleteValue(key)) {
        setLastAction(`Удаление: ${key}`);
        console.log('\n' + HRStorage.getAllInfo());
    }
}

function getEmployeeHandler() {
    console.clear();
    console.log('=== ПОИСК ИНФОРМАЦИИ О СОТРУДНИКЕ (ООП) ===');
    
    const keys = HRStorage.GetKeys();
    
    if (keys.length === 0) {
        console.log('В базе данных нет сотрудников.');
        return;
    }
    
    console.log('Доступные табельные номера:');
    keys.forEach(key => console.log(`  - ${key}`));
    
    let key = prompt('Введите табельный номер сотрудника:', '');
    if (key === null) {
        console.log('Операция отменена пользователем.');
        return;
    }
    
    const value = HRStorage.GetValue(key);
    if (value !== undefined) {
        setLastAction(`Поиск: ${key}`);
        if (typeof value === 'object' && value !== null) {
            console.log(`📋 Табельный номер: ${key}`);
            console.log(`   ФИО: ${value.fio || 'Не указано'}`);
            console.log(`   Должность: ${value.position || 'Не указана'}`);
            console.log(`   Дата приема: ${value.hireDate || 'Не указана'}`);
            console.log(`   Полная информация: ${value.fullInfo || 'Нет'}`);
        } else {
            console.log(`📋 Табельный номер: ${key} | Информация: ${value}`);
        }
    } else {
        console.log(`❌ нет информации о сотруднике с табельным номером ${key}`);
    }
}

function listAllEmployeesHandler() {
    console.clear();
    console.log('=== ПЕРЕЧЕНЬ ВСЕХ СОТРУДНИКОВ (ООП) ===');
    
    const keys = HRStorage.GetKeys();
    
    if (keys.length === 0) {
        console.log('📭 В базе данных нет сотрудников.');
        return;
    }
    
    console.log('Список всех табельных номеров:');
    keys.forEach((key, index) => {
        const emp = HRStorage.GetValue(key);
        const empName = emp?.fio || emp?.fullInfo || 'Нет данных';
        console.log(`  ${index + 1}. ${key} - ${empName}`);
    });
    
    console.log(`\n👥 Всего сотрудников в базе: ${keys.length}`);
    console.log('\nДетальная информация:');
    console.log(HRStorage.getAllInfo());
    
    setLastAction('Просмотр всех');
}

function addSampleData() {
    console.clear();
    console.log('=== ЗАГРУЗКА ТЕСТОВЫХ ДАННЫХ (ООП) ===');
    
    HRStorage.AddValue('ТН-001', {
        fio: 'Иванов Иван Иванович',
        position: 'Начальник отдела кадров',
        hireDate: '15.01.2020',
        fullInfo: 'Иванов И.И., Начальник отдела кадров, с 15.01.2020'
    });
    
    HRStorage.AddValue('ТН-042', {
        fio: 'Петрова Мария Сергеевна',
        position: 'Специалист по подбору',
        hireDate: '10.03.2021',
        fullInfo: 'Петрова М.С., Специалист по подбору, с 10.03.2021'
    });
    
    HRStorage.AddValue('ТН-089', {
        fio: 'Сидоров Алексей Владимирович',
        position: 'Инспектор по кадрам',
        hireDate: '23.06.2022',
        fullInfo: 'Сидоров А.В., Инспектор по кадрам, с 23.06.2022'
    });
    
    HRStorage.AddValue('ТН-115', {
        fio: 'Козлова Елена Петровна',
        position: 'Делопроизводитель',
        hireDate: '01.09.2023',
        fullInfo: 'Козлова Е.П., Делопроизводитель, с 01.09.2023'
    });
    
    console.log('\n' + HRStorage.getAllInfo());
    setLastAction('Загрузка тестовых данных');
}

function resetStorage() {
    console.clear();
    console.log('=== СБРОС ХРАНИЛИЩА ===');
    HRStorage.Reset();
    console.log(HRStorage.getAllInfo());
    setLastAction('Очистка хранилища');
}