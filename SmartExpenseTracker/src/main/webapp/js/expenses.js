/**
 * expenses.js – Expense Management Module
 * -----------------------------------------
 * Handles:
 *  - Load and display expense list via AJAX (GET /api/expense)
 *  - Add expense via AJAX (POST /api/expense)
 *  - Edit expense via AJAX (PUT /api/expense)
 *  - Delete expense via AJAX (DELETE /api/expense?id=X)
 *  - Filter by category, month, year
 *  - Search by description keyword
 *  - Toast notifications for all actions
 *
 * Technologies: jQuery, AJAX, Bootstrap 5 Modals
 */

$(document).ready(function () {

    // ── Session Guard ─────────────────────────────────────────────────────────
    if (sessionStorage.getItem('loggedIn') !== 'true') {
        window.location.href = 'index.html';
        return;
    }

    // ── Initialize ─────────────────────────────────────────────────────────────
    initSidebar();
    loadExpenses();

    // ── Category Icon/Color maps ──────────────────────────────────────────────
    const CATEGORY_ICONS = {
        'Food':'🍔','Transport':'🚗','Shopping':'🛒','Bills':'📋',
        'Entertainment':'🎬','Health':'💊','Education':'📚','Others':'📦'
    };
    const CATEGORY_CLASS = {
        'Food':'badge-food','Transport':'badge-transport','Shopping':'badge-shopping',
        'Bills':'badge-bills','Entertainment':'badge-entertainment',
        'Health':'badge-health','Education':'badge-education','Others':'badge-others'
    };

    // ── Load Expenses (with optional filters) ─────────────────────────────────
    function loadExpenses(params) {
        params = params || {};
        $.ajax({
            url:      'api/expense',
            type:     'GET',
            data:     params,
            success:  function (res) {
                if (!res.success) { showToast(res.message, 'error'); return; }
                renderTable(res.expenses);
                $('#expenseCount').text(res.count);
            },
            error: function (xhr) {
                if (xhr.status === 401) { sessionStorage.clear(); window.location.href = 'index.html'; }
                else showToast('Failed to load expenses.', 'error');
            }
        });
    }

    // ── Render Table Rows ─────────────────────────────────────────────────────
    function renderTable(expenses) {
        const tbody = $('#expenseTableBody');

        if (!expenses || expenses.length === 0) {
            tbody.html(`<tr><td colspan="7">
                <div class="empty-state">
                    <div class="empty-icon">💸</div>
                    <h4>No expenses found</h4>
                    <p>Try adjusting filters or add a new expense.</p>
                </div></td></tr>`);
            return;
        }

        let html = '';
        expenses.forEach(function (exp, idx) {
            const badgeClass = CATEGORY_CLASS[exp.category] || 'badge-others';
            const icon       = CATEGORY_ICONS[exp.category]  || '📦';
            const date       = formatDate(exp.expenseDate);

            html += `
            <tr>
                <td style="color:var(--text-muted);">${idx + 1}</td>
                <td>${date}</td>
                <td>
                    <span class="badge-category ${badgeClass}">
                        ${icon} ${escHtml(exp.category)}
                    </span>
                </td>
                <td style="font-weight:700; color:var(--danger);">
                    ${formatCurrency(exp.amount)}
                </td>
                <td><span class="badge-payment">${escHtml(exp.paymentMode)}</span></td>
                <td style="color:var(--text-muted); max-width:180px; overflow:hidden;
                           text-overflow:ellipsis; white-space:nowrap;">
                    ${exp.description ? escHtml(exp.description) : '–'}
                </td>
                <td>
                    <button class="btn-sm-icon btn-edit me-1"
                            onclick="editExpense(${exp.id})" title="Edit">
                        <i class="bi bi-pencil"></i>
                    </button>
                    <button class="btn-sm-icon btn-delete"
                            onclick="confirmDelete(${exp.id})" title="Delete">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            </tr>`;
        });
        tbody.html(html);
    }

    // ── Set today's date as default in Add Modal ──────────────────────────────
    $('#addExpenseBtn, [data-bs-target="#expenseModal"]').on('click', function () {
        resetForm();
        $('#expenseModalTitle').text('Add Expense');
        $('#expDate').val(new Date().toISOString().split('T')[0]);
    });

    // ── Save Expense (Add or Edit) ────────────────────────────────────────────
    $('#saveExpenseBtn').on('click', function () {
        const id          = $('#expenseId').val();
        const amount      = parseFloat($('#expAmount').val());
        const category    = $('#expCategory').val();
        const paymentMode = $('#expPayment').val();
        const expenseDate = $('#expDate').val();
        const description = $('#expDesc').val().trim();

        // Validation
        if (!amount || amount <= 0) { showToast('Please enter a valid amount.', 'error'); return; }
        if (!category)    { showToast('Please select a category.', 'error'); return; }
        if (!paymentMode) { showToast('Please select a payment mode.', 'error'); return; }
        if (!expenseDate) { showToast('Please select a date.', 'error'); return; }

        const payload = { amount, category, paymentMode, expenseDate, description };
        const isEdit  = id && id !== '';

        if (isEdit) payload.id = parseInt(id);

        $.ajax({
            url:         'api/expense',
            type:        isEdit ? 'PUT' : 'POST',
            contentType: 'application/json',
            data:        JSON.stringify(payload),
            success: function (res) {
                if (res.success) {
                    bootstrap.Modal.getInstance(document.getElementById('expenseModal')).hide();
                    showToast(res.message, 'success');
                    loadExpenses(getFilters()); // Reload with current filters
                } else {
                    showToast(res.message, 'error');
                }
            },
            error: function () { showToast('Failed to save expense.', 'error'); }
        });
    });

    // ── Edit Expense – fetch and populate modal ───────────────────────────────
    window.editExpense = function (id) {
        $.ajax({
            url:  'api/expense',
            type: 'GET',
            data: { id: id },
            success: function (res) {
                if (!res.success) { showToast('Could not load expense.', 'error'); return; }
                const exp = res.expense;
                $('#expenseId').val(exp.id);
                $('#expAmount').val(exp.amount);
                $('#expCategory').val(exp.category);
                $('#expPayment').val(exp.paymentMode);
                $('#expDate').val(exp.expenseDate);
                $('#expDesc').val(exp.description);
                $('#expenseModalTitle').text('Edit Expense');
                new bootstrap.Modal(document.getElementById('expenseModal')).show();
            },
            error: function () { showToast('Error loading expense details.', 'error'); }
        });
    };

    // ── Delete Expense ────────────────────────────────────────────────────────
    let deleteTargetId = null;

    window.confirmDelete = function (id) {
        deleteTargetId = id;
        new bootstrap.Modal(document.getElementById('deleteModal')).show();
    };

    $('#confirmDeleteBtn').on('click', function () {
        if (!deleteTargetId) return;
        $.ajax({
            url:     'api/expense?id=' + deleteTargetId,
            type:    'DELETE',
            success: function (res) {
                bootstrap.Modal.getInstance(document.getElementById('deleteModal')).hide();
                if (res.success) {
                    showToast(res.message, 'success');
                    loadExpenses(getFilters());
                } else {
                    showToast(res.message, 'error');
                }
                deleteTargetId = null;
            },
            error: function () { showToast('Failed to delete expense.', 'error'); }
        });
    });

    // ── Filters & Search ──────────────────────────────────────────────────────
    function getFilters() {
        return {
            category: $('#filterCategory').val(),
            month:    $('#filterMonth').val(),
            year:     $('#filterYear').val(),
            search:   $('#searchExpense').val().trim()
        };
    }

    $('#applyFilterBtn').on('click', function () {
        loadExpenses(getFilters());
    });

    // Live search on keyup (300ms debounce)
    let searchTimer;
    $('#searchExpense').on('keyup', function () {
        clearTimeout(searchTimer);
        searchTimer = setTimeout(function () {
            loadExpenses(getFilters());
        }, 300);
    });

    $('#clearFilterBtn').on('click', function () {
        $('#filterCategory').val('');
        $('#filterMonth').val('');
        $('#filterYear').val('');
        $('#searchExpense').val('');
        loadExpenses();
    });

    // ── Sidebar & Logout ──────────────────────────────────────────────────────
    function initSidebar() {
        const fullname = sessionStorage.getItem('fullname') || 'User';
        const email    = sessionStorage.getItem('email')    || '';
        $('#sidebarName').text(fullname);
        $('#sidebarEmail').text(email);
        $('#sidebarAvatar').text(fullname.charAt(0).toUpperCase());
    }

    $('#logoutBtn').on('click', function () {
        $.post('api/logout', function () {
            sessionStorage.clear();
            window.location.href = 'index.html';
        });
    });

    $('#hamburger').on('click', function () {
        $('#sidebar').toggleClass('open');
    });

    // ── Reset Form ────────────────────────────────────────────────────────────
    function resetForm() {
        $('#expenseId').val('');
        $('#expenseForm')[0].reset();
    }

    // ── Toast Notification ────────────────────────────────────────────────────
    function showToast(message, type) {
        const icons = { success:'bi-check-circle', error:'bi-x-circle',
                        warning:'bi-exclamation-triangle', info:'bi-info-circle' };
        const toast = $(`
            <div class="toast-msg toast-${type}">
                <i class="bi ${icons[type] || 'bi-info-circle'}"></i>
                <span>${escHtml(message)}</span>
            </div>`);
        $('#toastContainer').append(toast);
        setTimeout(function () { toast.remove(); }, 3000);
    }

    // ── Utilities ─────────────────────────────────────────────────────────────
    function formatCurrency(val) {
        return '₹' + (val || 0).toLocaleString('en-IN', {
            minimumFractionDigits: 2, maximumFractionDigits: 2
        });
    }
    function formatDate(dateStr) {
        if (!dateStr) return '–';
        return new Date(dateStr).toLocaleDateString('en-IN', {
            day: '2-digit', month: 'short', year: 'numeric'
        });
    }
    function escHtml(str) {
        return String(str || '').replace(/[&<>"']/g, s =>
            ({ '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;' })[s]);
    }

}); // end document.ready
