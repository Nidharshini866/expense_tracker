/**
 * income.js – Income Management Module
 * ---------------------------------------
 * Handles:
 *  - Load and display income list via AJAX (GET /api/income)
 *  - Add income via AJAX (POST /api/income)
 *  - Edit income via AJAX (PUT /api/income)
 *  - Delete income via AJAX (DELETE /api/income?id=X)
 *  - Filter by month and year
 *  - Summary stats (total, this month, record count)
 *  - Toast notifications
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
    setCurrentMonthDefaults();
    loadIncome();
    loadSummaryStats();

    const SOURCE_ICONS = {
        'Salary':'💼','Freelance':'💻','Business':'🏪',
        'Investment':'📈','Rental':'🏠','Gift':'🎁','Others':'📦'
    };

    // ── Set default month/year on filter + form ───────────────────────────────
    function setCurrentMonthDefaults() {
        const now = new Date();
        const month = now.getMonth() + 1;
        const year  = now.getFullYear();
        $('#filterMonth').val(month);
        $('#filterYear').val(year);
        $('#incDate').val(now.toISOString().split('T')[0]);

        const monthName = now.toLocaleString('en-IN', { month: 'long' });
        $('#currentMonthLabel').text(monthName + ' ' + year);
    }

    // ── Load Income (with optional filters) ───────────────────────────────────
    function loadIncome(params) {
        params = params || {};
        $.ajax({
            url:  'api/income',
            type: 'GET',
            data: params,
            success: function (res) {
                if (!res.success) { showToast(res.message, 'error'); return; }
                renderTable(res.income);
                $('#incomeCount').text(res.count);
            },
            error: function (xhr) {
                if (xhr.status === 401) { sessionStorage.clear(); window.location.href = 'index.html'; }
                else showToast('Failed to load income records.', 'error');
            }
        });
    }

    // ── Load Summary Stats (total income, monthly income, count) ─────────────
    function loadSummaryStats() {
        const now = new Date();
        $.ajax({
            url:  'api/income',
            type: 'GET',
            data: {},
            success: function (res) {
                if (!res.success) return;
                // Total income
                const total = res.income.reduce((sum, i) => sum + i.amount, 0);
                $('#totalIncome').text(formatCurrency(total));
                $('#incomeRecordCount').text(res.income.length);

                // Monthly income
                const month = now.getMonth() + 1;
                const year  = now.getFullYear();
                const monthly = res.income
                    .filter(i => {
                        const d = new Date(i.incomeDate);
                        return d.getMonth() + 1 === month && d.getFullYear() === year;
                    })
                    .reduce((sum, i) => sum + i.amount, 0);
                $('#monthlyIncomeStat').text(formatCurrency(monthly));
            }
        });
    }

    // ── Render Table ──────────────────────────────────────────────────────────
    function renderTable(incomeList) {
        const tbody = $('#incomeTableBody');

        if (!incomeList || incomeList.length === 0) {
            tbody.html(`<tr><td colspan="6">
                <div class="empty-state">
                    <div class="empty-icon">💵</div>
                    <h4>No income records</h4>
                    <p>Add your salary, freelance or other income sources.</p>
                </div></td></tr>`);
            return;
        }

        let html = '';
        incomeList.forEach(function (inc, idx) {
            const icon = SOURCE_ICONS[inc.source] || '📦';
            const date = formatDate(inc.incomeDate);
            html += `
            <tr>
                <td style="color:var(--text-muted);">${idx + 1}</td>
                <td>${date}</td>
                <td>
                    <span style="font-size:1rem; margin-right:0.35rem;">${icon}</span>
                    <strong>${escHtml(inc.source)}</strong>
                </td>
                <td style="font-weight:700; color:var(--success);">${formatCurrency(inc.amount)}</td>
                <td style="color:var(--text-muted); max-width:200px; overflow:hidden;
                           text-overflow:ellipsis; white-space:nowrap;">
                    ${inc.description ? escHtml(inc.description) : '–'}
                </td>
                <td>
                    <button class="btn-sm-icon btn-edit me-1"
                            onclick="editIncome(${inc.id})" title="Edit">
                        <i class="bi bi-pencil"></i>
                    </button>
                    <button class="btn-sm-icon btn-delete"
                            onclick="confirmDelete(${inc.id})" title="Delete">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            </tr>`;
        });
        tbody.html(html);
    }

    // ── Open Add Modal ────────────────────────────────────────────────────────
    $('#addIncomeBtn').on('click', function () {
        resetForm();
        $('#incomeModalTitle').text('Add Income');
        $('#incDate').val(new Date().toISOString().split('T')[0]);
    });

    // ── Save Income (Add or Edit) ─────────────────────────────────────────────
    $('#saveIncomeBtn').on('click', function () {
        const id          = $('#incomeId').val();
        const amount      = parseFloat($('#incAmount').val());
        const source      = $('#incSource').val();
        const incomeDate  = $('#incDate').val();
        const description = $('#incDesc').val().trim();

        if (!amount || amount <= 0) { showToast('Please enter a valid amount.', 'error'); return; }
        if (!source)    { showToast('Please select an income source.', 'error'); return; }
        if (!incomeDate){ showToast('Please select a date.', 'error'); return; }

        const payload = { amount, source, incomeDate, description };
        const isEdit  = id && id !== '';
        if (isEdit) payload.id = parseInt(id);

        $.ajax({
            url:         'api/income',
            type:        isEdit ? 'PUT' : 'POST',
            contentType: 'application/json',
            data:        JSON.stringify(payload),
            success: function (res) {
                if (res.success) {
                    bootstrap.Modal.getInstance(document.getElementById('incomeModal')).hide();
                    showToast(res.message, 'success');
                    loadIncome(getFilters());
                    loadSummaryStats();
                } else {
                    showToast(res.message, 'error');
                }
            },
            error: function () { showToast('Failed to save income.', 'error'); }
        });
    });

    // ── Edit Income ───────────────────────────────────────────────────────────
    window.editIncome = function (id) {
        $.ajax({
            url:  'api/income',
            type: 'GET',
            data: { id: id },
            success: function (res) {
                // The list call doesn't support single-id, so find from table
                showToast('Loading income record...', 'info');
                // Workaround: load all, find by id
                $.ajax({
                    url:  'api/income',
                    type: 'GET',
                    data: {},
                    success: function (allRes) {
                        const inc = allRes.income.find(i => i.id === id);
                        if (!inc) { showToast('Income record not found.', 'error'); return; }
                        $('#incomeId').val(inc.id);
                        $('#incAmount').val(inc.amount);
                        $('#incSource').val(inc.source);
                        $('#incDate').val(inc.incomeDate);
                        $('#incDesc').val(inc.description);
                        $('#incomeModalTitle').text('Edit Income');
                        new bootstrap.Modal(document.getElementById('incomeModal')).show();
                    }
                });
            }
        });
    };

    // ── Delete Income ─────────────────────────────────────────────────────────
    let deleteTargetId = null;

    window.confirmDelete = function (id) {
        deleteTargetId = id;
        new bootstrap.Modal(document.getElementById('deleteModal')).show();
    };

    $('#confirmDeleteBtn').on('click', function () {
        if (!deleteTargetId) return;
        $.ajax({
            url:  'api/income?id=' + deleteTargetId,
            type: 'DELETE',
            success: function (res) {
                bootstrap.Modal.getInstance(document.getElementById('deleteModal')).hide();
                if (res.success) {
                    showToast(res.message, 'success');
                    loadIncome(getFilters());
                    loadSummaryStats();
                } else {
                    showToast(res.message, 'error');
                }
                deleteTargetId = null;
            },
            error: function () { showToast('Failed to delete income.', 'error'); }
        });
    });

    // ── Filters ───────────────────────────────────────────────────────────────
    function getFilters() {
        return { month: $('#filterMonth').val(), year: $('#filterYear').val() };
    }

    $('#applyFilterBtn').on('click', function () { loadIncome(getFilters()); });
    $('#clearFilterBtn').on('click', function () {
        setCurrentMonthDefaults();
        loadIncome();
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

    $('#hamburger').on('click', function () { $('#sidebar').toggleClass('open'); });

    function resetForm() {
        $('#incomeId').val('');
        $('#incomeForm')[0].reset();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    function showToast(message, type) {
        const icons = { success:'bi-check-circle', error:'bi-x-circle',
                        warning:'bi-exclamation-triangle', info:'bi-info-circle' };
        const toast = $(`<div class="toast-msg toast-${type}">
            <i class="bi ${icons[type] || 'bi-info-circle'}"></i>
            <span>${escHtml(message)}</span></div>`);
        $('#toastContainer').append(toast);
        setTimeout(() => toast.remove(), 3000);
    }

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
