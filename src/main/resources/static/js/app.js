// Personal Finance Tracker - Custom JavaScript

// Initialize application when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    initializeApp();
});

function initializeApp() {
    // Initialize tooltips
    var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    var tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });

    // Initialize form validations
    initializeFormValidation();

    // Initialize transaction form enhancements
    initializeTransactionForm();

    // Initialize number formatting
    initializeNumberFormatting();

    // Auto-hide alerts after 5 seconds
    setTimeout(function() {
        var alerts = document.querySelectorAll('.alert');
        alerts.forEach(function(alert) {
            if (alert.classList.contains('alert-success') || alert.classList.contains('alert-info')) {
                var bsAlert = new bootstrap.Alert(alert);
                bsAlert.close();
            }
        });
    }, 5000);
}

// Form validation enhancement
function initializeFormValidation() {
    var forms = document.querySelectorAll('.needs-validation');
    
    Array.prototype.slice.call(forms).forEach(function(form) {
        form.addEventListener('submit', function(event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        }, false);
    });
}

// Transaction form enhancements
function initializeTransactionForm() {
    var typeSelect = document.getElementById('type');
    var categorySelect = document.getElementById('category');
    
    // Auto-set transaction type based on category selection
    if (categorySelect) {
        categorySelect.addEventListener('change', function() {
            var selectedOption = this.options[this.selectedIndex];
            if (selectedOption && selectedOption.getAttribute('data-type')) {
                var transactionType = selectedOption.getAttribute('data-type');
                if (typeSelect) {
                    typeSelect.value = transactionType;
                }
            }
        });
    }

    // Legacy support for existing type select functionality
    if (typeSelect && categorySelect) {
        typeSelect.addEventListener('change', function() {
            updateCategoryOptions(this.value);
        });

        // Initialize on page load
        if (typeSelect.value) {
            updateCategoryOptions(typeSelect.value);
        }
    }

    // Amount input formatting
    var amountInputs = document.querySelectorAll('input[type="number"][step="0.01"], .amount-input');
    amountInputs.forEach(function(input) {
        input.addEventListener('input', function(e) {
            // Allow only numbers and one decimal point
            var value = e.target.value.replace(/[^0-9.]/g, '');
            var parts = value.split('.');
            if (parts.length > 2) {
                value = parts[0] + '.' + parts.slice(1).join('');
            }
            if (parts[1] && parts[1].length > 2) {
                value = parts[0] + '.' + parts[1].substring(0, 2);
            }
            e.target.value = value;
        });
        
        input.addEventListener('blur', function() {
            if (this.value && !isNaN(this.value)) {
                var numValue = parseFloat(this.value);
                if (numValue >= 0) {
                    this.value = numValue.toFixed(2);
                    this.classList.remove('is-invalid');
                } else {
                    this.classList.add('is-invalid');
                }
            }
        });
        
        // Validate on form submit
        var form = input.closest('form');
        if (form) {
            form.addEventListener('submit', function(e) {
                var value = parseFloat(input.value);
                if (isNaN(value) || value <= 0) {
                    e.preventDefault();
                    input.classList.add('is-invalid');
                    input.focus();
                }
            });
        }
    });
}

function updateCategoryOptions(transactionType) {
    var categorySelect = document.getElementById('category');
    if (!categorySelect) return;

    // Clear current options
    categorySelect.innerHTML = '<option value="">Select a category</option>';

    // Get categories based on transaction type
    var categories = [];
    if (transactionType === 'INCOME') {
        categories = window.incomeCategories || [];
    } else if (transactionType === 'EXPENSE') {
        categories = window.expenseCategories || [];
    }

    // Add options
    categories.forEach(function(category) {
        var option = document.createElement('option');
        option.value = category.id;
        option.textContent = category.name;
        categorySelect.appendChild(option);
    });
}

// Number formatting utilities
function initializeNumberFormatting() {
    var currencyElements = document.querySelectorAll('.currency');
    currencyElements.forEach(function(element) {
        var value = parseFloat(element.textContent.replace(/[^0-9.-]+/g, ""));
        if (!isNaN(value)) {
            element.textContent = formatCurrency(value);
        }
    });
}

function formatCurrency(amount) {
    return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: 'USD'
    }).format(amount);
}

function formatPercentage(value) {
    return new Intl.NumberFormat('en-US', {
        style: 'percent',
        minimumFractionDigits: 1,
        maximumFractionDigits: 1
    }).format(value / 100);
}

// Date utilities
function formatDate(dateString) {
    var date = new Date(dateString);
    return new Intl.DateTimeFormat('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric'
    }).format(date);
}

function getCurrentMonth() {
    var now = new Date();
    return now.getMonth() + 1; // JavaScript months are 0-indexed
}

function getCurrentYear() {
    var now = new Date();
    return now.getFullYear();
}

// AJAX utilities
function makeAjaxRequest(url, method, data, successCallback, errorCallback) {
    var xhr = new XMLHttpRequest();
    xhr.open(method, url);
    xhr.setRequestHeader('Content-Type', 'application/json');
    
    // Add CSRF token if available
    var csrfToken = document.querySelector('meta[name="_csrf"]');
    var csrfHeader = document.querySelector('meta[name="_csrf_header"]');
    if (csrfToken && csrfHeader) {
        xhr.setRequestHeader(csrfHeader.getAttribute('content'), csrfToken.getAttribute('content'));
    }

    xhr.onload = function() {
        if (xhr.status >= 200 && xhr.status < 300) {
            if (successCallback) {
                try {
                    var response = JSON.parse(xhr.responseText);
                    successCallback(response);
                } catch (e) {
                    successCallback(xhr.responseText);
                }
            }
        } else {
            if (errorCallback) {
                errorCallback(xhr.statusText);
            } else {
                console.error('Request failed:', xhr.statusText);
            }
        }
    };

    xhr.onerror = function() {
        if (errorCallback) {
            errorCallback('Network error');
        } else {
            console.error('Network error occurred');
        }
    };

    if (data) {
        xhr.send(JSON.stringify(data));
    } else {
        xhr.send();
    }
}

// Chart utilities
function createLineChart(canvas, labels, datasets, options) {
    return new Chart(canvas, {
        type: 'line',
        data: {
            labels: labels,
            datasets: datasets
        },
        options: Object.assign({
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    beginAtZero: true
                }
            }
        }, options || {})
    });
}

function createDoughnutChart(canvas, labels, data, options) {
    return new Chart(canvas, {
        type: 'doughnut',
        data: {
            labels: labels,
            datasets: [{
                data: data,
                backgroundColor: [
                    '#FF6384', '#36A2EB', '#FFCE56', '#4BC0C0',
                    '#9966FF', '#FF9F40', '#FF6384', '#C9CBCF'
                ]
            }]
        },
        options: Object.assign({
            responsive: true,
            maintainAspectRatio: true,
            plugins: {
                legend: {
                    position: 'bottom'
                }
            }
        }, options || {})
    });
}

// Export functions for global use
window.FinanceTracker = {
    formatCurrency: formatCurrency,
    formatPercentage: formatPercentage,
    formatDate: formatDate,
    getCurrentMonth: getCurrentMonth,
    getCurrentYear: getCurrentYear,
    makeAjaxRequest: makeAjaxRequest,
    createLineChart: createLineChart,
    createDoughnutChart: createDoughnutChart
};

// Fetch exchange rates helper
function fetchExchangeRates(base) {
    return fetch('/api/exchange-rates?base=' + encodeURIComponent(base || 'USD'))
        .then(function(res) { return res.json(); })
        .catch(function(err) {
            console.error('Error fetching exchange rates:', err);
            throw err;
        });
}

window.FinanceTracker.fetchExchangeRates = fetchExchangeRates;