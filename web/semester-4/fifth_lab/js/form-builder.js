const FormA = [
    { label: 'Табельный номер:', elemtype: 'text1line', name: 'employeeId', width: 150, required: true, placeholder: 'ТН-111' },
    { label: 'ФИО сотрудника:', elemtype: 'text1line', name: 'fullName', width: 250, required: true, placeholder: 'Синяков Глеб Максимович' },
    { label: 'Должность:', elemtype: 'text1line', name: 'position', width: 200, required: true, placeholder: 'Начальник отдела' },
    { label: 'Дата приема:', elemtype: 'text1line', name: 'hireDate', width: 120, placeholder: 'ДД.ММ.ГГГГ' },
    { label: 'Оклад (руб.):', elemtype: 'text1line', name: 'salary', width: 100, placeholder: '95000' },
    { label: 'Email:', elemtype: 'text1line', name: 'email', width: 200, placeholder: 'glebassinyakov@gmail.com' },
    { label: 'Телефон:', elemtype: 'text1line', name: 'phone', width: 150, placeholder: '+375 (29) 352-11-31' },
    { label: 'Пол:', elemtype: 'radio', name: 'gender', options: ['Мужской', 'Женский'] },
    { label: 'Семейное положение:', elemtype: 'select', name: 'maritalStatus', options: ['Не выбрано', 'Холост/не замужем', 'Женат/замужем', 'Разведен(а)'] },
    { label: 'Наличие детей:', elemtype: 'check', name: 'hasChildren' },
    { label: 'Образование:', elemtype: 'textarea', name: 'education', rows: 3, cols: 40, placeholder: 'Высшее, БГУ, 2010' },
    { label: 'Примечания:', elemtype: 'textarea', name: 'notes', rows: 2, cols: 40, placeholder: 'Дополнительная информация' },
    { label: '', elemtype: 'button', value: 'Отправить', type: 'submit', class: 'btn-submit' },
    { label: '', elemtype: 'button', value: 'Сброс', type: 'reset', class: 'btn-reset' }
];

function createForm(formArray, formName) {
    const form = document.getElementById(formName);
    if (!form) return;
    
    form.innerHTML = '';
    
    formArray.forEach(item => {
        if (item.elemtype === 'button') {
            const button = document.createElement('button');
            button.type = item.type || 'button';
            button.textContent = item.value;
            if (item.class) button.className = item.class;
            
            const buttonContainer = document.createElement('div');
            buttonContainer.className = 'form-actions';
            buttonContainer.appendChild(button);
            form.appendChild(buttonContainer);
            return;
        }
        
        const row = document.createElement('div');
        row.className = 'form-row';
        
        if (item.label) {
            const label = document.createElement('label');
            label.className = 'form-label';
            label.textContent = item.label;
            row.appendChild(label);
        }
        
        const fieldDiv = document.createElement('div');
        fieldDiv.className = 'form-field';
        
        let input;
        switch (item.elemtype) {
            case 'text1line':
                input = document.createElement('input');
                input.type = 'text';
                input.style.width = (item.width || 200) + 'px';
                break;
                
            case 'check':
                input = document.createElement('input');
                input.type = 'checkbox';
                break;
                
            case 'radio':
                const radioGroup = document.createElement('div');
                radioGroup.className = 'radio-group';
                item.options.forEach(opt => {
                    const label = document.createElement('label');
                    const radio = document.createElement('input');
                    radio.type = 'radio';
                    radio.name = item.name;
                    radio.value = opt;
                    label.appendChild(radio);
                    label.appendChild(document.createTextNode(opt));
                    radioGroup.appendChild(label);
                });
                fieldDiv.appendChild(radioGroup);
                break;
                
            case 'select':
                const select = document.createElement('select');
                select.style.width = (item.width || 200) + 'px';
                item.options.forEach(opt => {
                    const option = document.createElement('option');
                    option.value = opt;
                    option.textContent = opt;
                    select.appendChild(option);
                });
                fieldDiv.appendChild(select);
                break;
                
            case 'textarea':
                input = document.createElement('textarea');
                input.rows = item.rows || 3;
                input.cols = item.cols || 40;
                input.style.width = (item.width || 300) + 'px';
                break;
        }
        
        if (input) {
            input.name = item.name;
            input.id = `field_${item.name}`;
            if (item.placeholder) input.placeholder = item.placeholder;
            if (item.required) input.required = true;
            
            fieldDiv.appendChild(input);
            
            const errorDiv = document.createElement('div');
            errorDiv.className = 'error-message';
            errorDiv.id = `error_${item.name}`;
            fieldDiv.appendChild(errorDiv);
        }
        
        if (item.elemtype !== 'radio') {
            row.appendChild(fieldDiv);
        } else {
            row.appendChild(fieldDiv);
        }
        
        form.appendChild(row);
    });
    
    attachValidationListeners();
}

function rebuildForm() {
    createForm(FormA, 'hrForm');
    console.log('Форма перестроена из массива FormA');
}

function resetForm() {
    const form = document.getElementById('hrForm');
    if (form) form.reset();
    clearAllErrors();
}