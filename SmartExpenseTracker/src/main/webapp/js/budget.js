/**
 * budget.js – Budget Management Module
 * -------------------------------------
 * Handles:
 *  - Session check (redirect to login if not authenticated)
 *  - Loading monthly budget via AJAX (GET /api/budget?month=X&year=Y)
 *  - Saving / updating budget via AJAX (POST /api/budget)
 *  - Rendering budget progress bar and alert thresholds
 *  - Sidebar user info + logout
 *
 * Technologies: jQuery, AJAX, Bootstrap 5
 */

$(document).ready(function () {

    // ── Session Guard ─────────────────────────────────────────────────────────
    if (sessionStorage.getItem('loggedIn') !== 'true') {
        window.location.href = 'index.html';
        return;
    }

    // ── Initialize ─────────────────────────────────────────────────────────────
    initSidebar();
    setCurrentDefaults();
    loadBudget();

    // ── Set default month/year on form and view selectors ─────────────────────
    function setCurrentDefaults() {
        const now = new Date();
        const month = now.getMonth() + 1; // getMonth() is 0-indexed
        const year  = now.getFullYear();

        // Form selectors
        $('#budgetMonth').val(month);
        $('#budgetYear').val(year);

        // View selectors
        $('#viewMonth').val(month);
        $('#viewYear').val(year);
    }

    // ── Load Budget Details ───────────────────────────────────────────────────
    function loadBudget() {
        const month = $('#viewMonth').val();
        const year  = $('#viewYear').val();

        // Clear existing states
        resetBudgetUI();

        $.ajax({
            url:  'api/budget',
            type: 'GET',
            data: { month: month, year: year },
            success: function (res) {
                if (!res.success) {
                    showToast(res.message || 'Failed to load budget.', 'error');
                    return;
                }
                renderBudget(res);
            },
            error: function (xhr) {
                if (xhr.status === 401) {
                    sessionStorage.clear();
                    window.location.href = 'index.html';
                } else {
                    showToast('Error loading budget details.', 'error');
                }
            }
        });
    }

    // ── Render Budget Data in UI ──────────────────────────────────────────────
    function renderBudget(data) {
        const budgetAmount = data.budget;
        const spent = data.spent;
        const remaining = data.remaining;
        const percentage = data.percentage; // Capped at 100 on server

        // Set card values
        $('#budgetSet').text(formatCurrency(budgetAmount));
        $('#budgetSpent').text(formatCurrency(spent));

        // Color & set remaining card
        const remainingEl = $('#budgetRemaining');
        remainingEl.text(formatCurrency(Math.abs(remaining)));
        if (remaining >= 0) {
            remainingEl.removeClass('negative').addClass('positive');
        } else {
            remainingEl.removeClass('positive').addClass('negative');
        }

        // Set progress bar limits
        $('#budgetMax').text(formatCurrency(budgetAmount));

        if (budgetAmount <= 0) {
            // No budget set for this month
            $('#noBudgetMsg').removeClass('d-none');
            $('#budgetBar').css('width', '0%');
            $('#budgetPct').text('0%').css('color', 'var(--text-muted)');
            $('#react-budget-circle').empty();
            return;
        }

        // Budget is set
        $('#noBudgetMsg').addClass('d-none');

        // Progress bar percentage calculation
        const actualPercent = (spent / budgetAmount) * 100;
        $('#budgetPct').text(actualPercent.toFixed(1) + '%');
        $('#budgetBar').css('width', Math.min(actualPercent, 100) + '%');

        // Mount React progress circle
        if (window.ReactUI) {
            ReactUI.mountCircularProgress('react-budget-circle', {
                percentage: actualPercent,
                label: 'Spent'
            });
        }

        // Alert banners & bar styling based on thresholds
        const bar = $('#budgetBar');
        bar.removeClass('danger warning');
        $('#budgetExceededAlert').addClass('d-none');
        $('#budgetWarningAlert').addClass('d-none');

        if (actualPercent >= 100) {
            bar.addClass('danger');
            $('#budgetPct').css('color', 'var(--danger)');
            $('#budgetExceededAlert').removeClass('d-none');
        } else if (actualPercent >= 80) {
            bar.addClass('warning');
            $('#budgetPct').css('color', 'var(--warning)');
            $('#budgetWarningAlert').removeClass('d-none');
        } else {
            $('#budgetPct').css('color', 'var(--success)');
        }
    }

    // ── Reset Budget UI elements before load ──────────────────────────────────
    function resetBudgetUI() {
        $('#budgetSet').text('₹0.00');
        $('#budgetSpent').text('₹0.00');
        $('#budgetRemaining').text('₹0.00').removeClass('positive negative');
        $('#budgetMax').text('₹0.00');
        $('#budgetBar').css('width', '0%').removeClass('danger warning');
        $('#budgetPct').text('0%').css('color', 'var(--text-muted)');
        $('#budgetExceededAlert').addClass('d-none');
        $('#budgetWarningAlert').addClass('d-none');
        $('#noBudgetMsg').addClass('d-none');
        $('#react-budget-circle').empty();
    }

    // ── Save Budget Form Submit ───────────────────────────────────────────────
    $('#budgetForm').on('submit', function (e) {
        e.preventDefault();

        const month  = parseInt($('#budgetMonth').val());
        const year   = parseInt($('#budgetYear').val());
        const amount = parseFloat($('#budgetAmount').val());

        if (isNaN(amount) || amount <= 0) {
            showToast('Please enter a budget amount greater than 0.', 'error');
            return;
        }

        $.ajax({
            url:         'api/budget',
            type:        'POST',
            contentType: 'application/json',
            data:        JSON.stringify({ month: month, year: year, amount: amount }),
            success: function (res) {
                if (res.success) {
                    showToast(res.message, 'success');
                    // Reset input
                    $('#budgetAmount').val('');
                    // Sync view month/year filters and reload
                    $('#viewMonth').val(month);
                    $('#viewYear').val(year);
                    loadBudget();
                } else {
                    showToast(res.message, 'error');
                }
            },
            error: function () {
                showToast('Failed to save budget record.', 'error');
            }
        });
    });

    // ── Filter and Refresh ────────────────────────────────────────────────────
    $('#loadBudgetBtn').on('click', function () {
        loadBudget();
    });

    $('#viewMonth, #viewYear').on('change', function () {
        loadBudget();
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

    // ── Toast Notification Helper ─────────────────────────────────────────────
    function showToast(message, type) {
        const icons = { success: 'bi-check-circle', error: 'bi-x-circle',
                        warning: 'bi-exclamation-triangle', info: 'bi-info-circle' };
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

    function escHtml(str) {
        return String(str || '').replace(/[&<>"']/g, s =>
            ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[s]);
    }

});
