// ===== ГЛОБАЛЬНЫЕ ФУНКЦИИ =====
document.addEventListener('DOMContentLoaded', function() {
    console.log('✅ JavaScript загружен');

    // Автоматическое скрытие сообщений через 5 секунд
    hideMessagesAfterDelay();

    // Валидация форм
    setupFormValidation();

    // Подтверждение удаления
    setupDeleteConfirmation();

    // Анимация для кнопок
    setupButtonAnimation();

    // Валидация номера телефона
    setupPhoneValidation();
});

// ===== АВТОМАТИЧЕСКОЕ СКРЫТИЕ СООБЩЕНИЙ =====
function hideMessagesAfterDelay() {
    const messages = document.querySelectorAll('.message');
    messages.forEach(function(message) {
        setTimeout(function() {
            message.style.opacity = '0';
            setTimeout(function() {
                message.style.display = 'none';
            }, 500);
        }, 5000);
    });
}

// ===== ВАЛИДАЦИЯ ФОРМ =====
function setupFormValidation() {
    const forms = document.querySelectorAll('form');
    forms.forEach(function(form) {
        form.addEventListener('submit', function(e) {
            if (!validateForm(this)) {
                e.preventDefault();
                showNotification('Пожалуйста, заполните все поля правильно', 'error');
            }
        });
    });
}

function validateForm(form) {
    let isValid = true;
    const inputs = form.querySelectorAll('input[required]');

    inputs.forEach(function(input) {
        if (!input.value.trim()) {
            isValid = false;
            input.style.borderColor = '#e74c3c';
            input.classList.add('error-shake');

            setTimeout(function() {
                input.classList.remove('error-shake');
            }, 500);
        } else {
            input.style.borderColor = '#27ae60';
        }
    });

    return isValid;
}

// ===== ПОДТВЕРЖДЕНИЕ УДАЛЕНИЯ =====
function setupDeleteConfirmation() {
    const deleteButtons = document.querySelectorAll('.delete-btn, .btn-danger[type="submit"]');
    deleteButtons.forEach(function(button) {
        button.addEventListener('click', function(e) {
            if (!confirm('⚠️ Вы уверены, что хотите удалить эту запись?')) {
                e.preventDefault();
            }
        });
    });
}

// ===== АНИМАЦИЯ КНОПОК =====
function setupButtonAnimation() {
    const buttons = document.querySelectorAll('.btn');
    buttons.forEach(function(button) {
        button.addEventListener('mouseenter', function() {
            this.style.transform = 'translateY(-2px)';
        });

        button.addEventListener('mouseleave', function() {
            this.style.transform = 'translateY(0)';
        });

        button.addEventListener('mousedown', function() {
            this.style.transform = 'translateY(0)';
        });

        button.addEventListener('mouseup', function() {
            this.style.transform = 'translateY(-2px)';
        });
    });
}

// ===== ВАЛИДАЦИЯ ТЕЛЕФОНА =====
function setupPhoneValidation() {
    const phoneInputs = document.querySelectorAll('input[name="phoneNumber"]');
    phoneInputs.forEach(function(input) {
        input.addEventListener('input', function() {
            validatePhone(this);
        });

        input.addEventListener('blur', function() {
            if (this.value && !validatePhone(this, true)) {
                showNotification('Неверный формат телефона. Используйте +375 XX XXX-XX-XX', 'error');
            }
        });
    });
}

function validatePhone(input, showError = false) {
    const phoneRegex = /^\+375\d{9}$|^\d{11}$|^\+375\s\d{2}\s\d{3}-\d{2}-\d{2}$/;
    const isValid = phoneRegex.test(input.value);

    if (isValid) {
        input.style.borderColor = '#27ae60';
        input.style.backgroundColor = '#f0fff0';
        return true;
    } else {
        input.style.borderColor = '#e74c3c';
        input.style.backgroundColor = '#fff0f0';
        return false;
    }
}

// ===== ПОКАЗ УВЕДОМЛЕНИЙ =====
function showNotification(message, type = 'info') {
    const notification = document.createElement('div');
    notification.className = `message ${type}`;
    notification.textContent = message;
    notification.style.position = 'fixed';
    notification.style.top = '20px';
    notification.style.right = '20px';
    notification.style.zIndex = '9999';
    notification.style.animation = 'slideIn 0.5s ease';

    document.body.appendChild(notification);

    setTimeout(function() {
        notification.style.opacity = '0';
        setTimeout(function() {
            notification.remove();
        }, 500);
    }, 3000);
}

// ===== ФИЛЬТРАЦИЯ ТАБЛИЦЫ =====
function filterTable() {
    const input = document.getElementById('searchInput');
    const filter = input.value.toUpperCase();
    const table = document.querySelector('table');

    if (!table) return;

    const rows = table.getElementsByTagName('tr');

    for (let i = 1; i < rows.length; i++) {
        const cells = rows[i].getElementsByTagName('td');
        let found = false;

        for (let j = 0; j < cells.length; j++) {
            const cell = cells[j];
            if (cell) {
                const textValue = cell.textContent || cell.innerText;
                if (textValue.toUpperCase().indexOf(filter) > -1) {
                    found = true;
                    break;
                }
            }
        }

        rows[i].style.display = found ? '' : 'none';
    }
}

// ===== ЭКСПОРТ В CSV =====
function exportToCSV() {
    const table = document.querySelector('table');
    if (!table) return;

    let csv = [];
    const rows = table.querySelectorAll('tr');

    for (let i = 0; i < rows.length; i++) {
        const row = [], cols = rows[i].querySelectorAll('td, th');

        for (let j = 0; j < cols.length; j++) {
            let data = cols[j].innerText.replace(/"/g, '""');
            row.push('"' + data + '"');
        }

        csv.push(row.join(','));
    }

    const csvContent = csv.join('\n');
    const blob = new Blob([csvContent], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');

    a.href = url;
    a.download = 'phonebook_export.csv';
    a.click();

    window.URL.revokeObjectURL(url);
    showNotification('✅ Экспорт выполнен успешно', 'success');
}

// ===== ОЧИСТКА ФОРМЫ =====
function clearForm() {
    const form = document.querySelector('form');
    if (form) {
        form.reset();
        const inputs = form.querySelectorAll('input');
        inputs.forEach(function(input) {
            input.style.borderColor = '#ddd';
            input.style.backgroundColor = '';
        });
    }
}

// ===== ДОБАВЛЕНИЕ КНОПКИ ПОИСКА =====
function addSearchBox() {
    const tableContainer = document.querySelector('.table-container');
    if (!tableContainer) return;

    const searchDiv = document.createElement('div');
    searchDiv.style.marginBottom = '1rem';
    searchDiv.innerHTML = `
        <input type="text" id="searchInput" placeholder="🔍 Поиск по таблице..." 
               style="width: 100%; padding: 0.8rem; border: 2px solid #ddd; border-radius: 5px;">
    `;

    tableContainer.insertBefore(searchDiv, tableContainer.firstChild);

    document.getElementById('searchInput').addEventListener('keyup', filterTable);
}

// Вызываем добавление поиска, если есть таблица
if (document.querySelector('table')) {
    addSearchBox();
}