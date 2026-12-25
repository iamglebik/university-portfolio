const validationRules = {
    employeeId: {
        required: true,
        pattern: /^ТН-\d{3}$/,
        message: 'Формат: ТН-001 (ТН- и три цифры)'
    },
    fullName: {
        required: true,
        pattern: /^[А-Яа-яЁё\s]+$/,
        minLength: 5,
        message: 'Только буквы, минимум 5 символов'
    },
    position: {
        required: true,
        minLength: 3,
        message: 'Минимум 3 символа'
    },
    hireDate: {
        pattern: /^\d{2}\.\d{2}\.\d{4}$/,
        message: 'Формат: ДД.ММ.ГГГГ (например: 01.02.2025)'
    },
    salary: {
        pattern: /^\d+$/,
        min: 1,
        message: 'Только положительные числа'
    },
    email: {
        pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
        message: 'Неверный формат email'
    },
    phone: {
        pattern: /^\+375 \(\d{2}\) \d{3}-\d{2}-\d{2}$/,
        message: 'Формат: +375 (XX) XXX-XX-XX'
    }
};

function validateField(field) {
    const value = field.value.trim();
    const name = field.name;
    const rule = validationRules[name];
    let error = '';
    
    if (rule) {
        if (rule.required && !value) {
            error = 'Обязательное поле';
        } else if (value) {
            if (rule.minLength && value.length < rule.minLength) {
                error = `Минимум ${rule.minLength} символов`;
            } else if (rule.pattern && !rule.pattern.test(value)) {
                error = rule.message;
            } else if (rule.min && parseInt(value) < rule.min) {
                error = `Значение должно быть >= ${rule.min}`;
            }
        }
    }
    
    showFieldError(field, error);
    return !error;
}

function showFieldError(field, errorMessage) {
    const errorDiv = document.getElementById(`error_${field.name}`);
    if (errorDiv) {
        errorDiv.textContent = errorMessage;
        if (errorMessage) {
            field.classList.add('error');
        } else {
            field.classList.remove('error');
        }
    }
}

function clearAllErrors() {
    document.querySelectorAll('.error-message').forEach(el => {
        el.textContent = '';
    });
    document.querySelectorAll('.error').forEach(el => {
        el.classList.remove('error');
    });
}

function attachValidationListeners() {
    const fields = document.querySelectorAll('#hrForm input, #hrForm select, #hrForm textarea');
    fields.forEach(field => {
        field.removeEventListener('input', validateFieldHandler);
        field.removeEventListener('change', validateFieldHandler);
        field.addEventListener('input', validateFieldHandler);
        field.addEventListener('change', validateFieldHandler);
    });
}

function validateFieldHandler(e) {
    validateField(e.target);
}

function validateAllFields() {
    let isValid = true;
    const fields = document.querySelectorAll('#hrForm input, #hrForm select, #hrForm textarea');
    
    fields.forEach(field => {
        if (field.type !== 'button' && field.type !== 'submit' && field.type !== 'reset') {
            if (!validateField(field)) {
                isValid = false;
            }
        }
    });
    
    const consoleDiv = document.getElementById('validation-console');
    if (consoleDiv) {
        if (isValid) {
            consoleDiv.innerHTML = '✅ Все поля заполнены правильно!';
        } else {
            consoleDiv.innerHTML = '❌ Есть ошибки в форме. Проверьте подсвеченные поля.';
        }
    }
    
    return isValid;
}

function handleSubmit(event) {
    event.preventDefault();
    
    const isValid = validateAllFields();
    
    if (isValid) {
        const formData = new FormData(event.target);
        const data = {};
        formData.forEach((value, key) => { data[key] = value; });
        
        const hrStorage = new TLocalStorage('hr_employee_');
        if (data.employeeId) {
            hrStorage.setItem(data.employeeId, data);
        }
        
        alert('Форма успешно отправлена! Данные сохранены в localStorage');
    } else {
        alert('Исправьте ошибки в форме');
    }
    
    return false;
}

function fillSampleData() {
    document.getElementById('field_employeeId').value = 'ТН-123';
    document.getElementById('field_fullName').value = 'Иванов Иван Иванович';
    document.getElementById('field_position').value = 'Начальник отдела';
    document.getElementById('field_hireDate').value = '15.01.2020';
    document.getElementById('field_salary').value = '95000';
    document.getElementById('field_email').value = 'ivanov@company.ru';
    document.getElementById('field_phone').value = '+375 (29) 123-45-67';
    
    document.querySelectorAll('input[name="gender"]').forEach(radio => {
        if (radio.value === 'Мужской') radio.checked = true;
    });
    
    document.getElementById('field_education').value = 'Высшее, БГУ, 2010';
    
    validateAllFields();
}