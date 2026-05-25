/**
 * dashboard.js – Dashboard Module
 * ---------------------------------
 * Handles:
 *  - Session check (redirect to login if not authenticated)
 *  - AJAX call to GET /api/dashboard for all summary data
 *  - Populating stat cards (income, expenses, balance, budget)
 *  - Rendering recent transactions list
 *  - Rendering Pie Chart (category-wise spending) using Chart.js
 *  - Rendering Bar Chart (monthly expense trend) using Chart.js
 *  - Sidebar user info + logout
 *  - Budget exceeded alert banner
 *
 * Technologies: jQuery, AJAX, Chart.js 4
 */

$(document).ready(function () {

    // ── Session Guard ─────────────────────────────────────────────────────────
    if (sessionStorage.getItem('loggedIn') !== 'true') {
        window.location.href = 'index.html';
        return;
    }

    // Chart instances (kept globally to allow destroy/recreate on refresh)
    let pieChartInstance = null;
    let barChartInstance = null;

    // ── Initialize sidebar ────────────────────────────────────────────────────
    initSidebar();

    // ── Display today's date ──────────────────────────────────────────────────
    const now = new Date();
    $('#currentDate').text(now.toLocaleDateString('en-IN', {
        weekday: 'long', year: 'numeric', month: 'long', day: 'numeric'
    }));

    // ── Load Dashboard Data ───────────────────────────────────────────────────
    loadDashboard();

    function loadDashboard() {
        $.ajax({
            url:  'api/dashboard',
            type: 'GET',
            success: function (data) {
                if (!data.success) {
                    // Session expired – redirect to login
                    sessionStorage.clear();
                    window.location.href = 'index.html';
                    return;
                }
                populateCards(data);
                populateRecentTransactions(data.recentExpenses);
                renderPieChart(data.categoryData);
                renderBarChart(data.monthlyTrend);
                checkBudgetAlert(data);
            },
            error: function (xhr) {
                if (xhr.status === 401) {
                    sessionStorage.clear();
                    window.location.href = 'index.html';
                }
            }
        });
    }

    // ── Populate Stat Cards ───────────────────────────────────────────────────
    function populateCards(data) {
        $('#totalIncome').text(formatCurrency(data.totalIncome));
        $('#totalExpenses').text(formatCurrency(data.totalExpenses));

        // Balance card (positive = green, negative = red)
        const balanceEl = $('#netBalance');
        balanceEl.text(formatCurrency(Math.abs(data.balance)));
        if (data.balance < 0) {
            balanceEl.css('color', 'var(--danger)');
        }

        // Monthly budget card
        $('#monthlyBudget').text(
            data.monthlyBudget > 0 ? formatCurrency(data.monthlyBudget) : '₹0.00'
        );

        const remaining = data.remainingBudget;
        if (data.monthlyBudget > 0) {
            $('#budgetRemaining').text(
                remaining >= 0
                    ? formatCurrency(remaining) + ' left'
                    : '₹' + formatNum(Math.abs(remaining)) + ' over budget'
            ).css('color', remaining >= 0 ? 'var(--success)' : 'var(--danger)');
        } else {
            $('#budgetRemaining').text('Not set this month');
        }

        // Monthly summary section
        $('#monthlyIncome').text(formatCurrency(data.monthlyIncome));
        $('#monthlyExpenses').text(formatCurrency(data.monthlyExpenses));

        // Budget progress bar & React progress circle
        if (data.monthlyBudget > 0) {
            const pct = (data.monthlyExpenses / data.monthlyBudget) * 100;
            const displayPct = Math.min(pct, 100);
            $('#budgetProgressBar').css('width', displayPct + '%');
            $('#budgetPct').text(pct.toFixed(1) + '%');

            // Color the bar by usage
            if (pct >= 100) {
                $('#budgetProgressBar').addClass('danger').removeClass('warning');
            } else if (pct >= 80) {
                $('#budgetProgressBar').addClass('warning').removeClass('danger');
            } else {
                $('#budgetProgressBar').removeClass('danger warning');
            }

            // Mount React progress circle
            if (window.ReactUI) {
                ReactUI.mountCircularProgress('react-budget-circle', {
                    percentage: pct,
                    label: 'Budget Used'
                });
            }
        } else {
            $('#budgetProgressBar').css('width', '0%');
            $('#budgetPct').text('0%');
            $('#react-budget-circle').html(`
                <div class="empty-state py-2 text-center">
                    <span style="font-size:1.8rem; opacity:0.5;">🎯</span>
                    <h5 class="mt-1" style="font-size:0.85rem; color:var(--text-muted);">No Budget Set</h5>
                </div>
            `);
        }
    }

    // ── Budget Exceeded Alert Banner ──────────────────────────────────────────
    function checkBudgetAlert(data) {
        if (data.monthlyBudget > 0 && data.monthlyExpenses > data.monthlyBudget) {
            $('#budgetAlertBanner').removeClass('d-none');
        }
    }

    // ── Recent Transactions Widget ────────────────────────────────────────────
    function populateRecentTransactions(expenses) {
        const container = $('#recentTransactions');
        if (!expenses || expenses.length === 0) {
            container.html(`
                <div class="empty-state">
                    <div class="empty-icon">💳</div>
                    <h4>No transactions yet</h4>
                    <p>Add your first expense to get started!</p>
                </div>`);
            return;
        }

        const categoryIcons = {
            'Food': '🍔', 'Transport': '🚗', 'Shopping': '🛒',
            'Bills': '📋', 'Entertainment': '🎬', 'Health': '💊',
            'Education': '📚', 'Others': '📦'
        };
        const categoryColors = {
            'Food': 'rgba(239,68,68,0.15)', 'Transport': 'rgba(59,130,246,0.15)',
            'Shopping': 'rgba(168,85,247,0.15)', 'Bills': 'rgba(245,158,11,0.15)',
            'Entertainment': 'rgba(236,72,153,0.15)', 'Health': 'rgba(16,185,129,0.15)',
            'Education': 'rgba(99,102,241,0.15)', 'Others': 'rgba(148,163,184,0.15)'
        };

        let html = '';
        expenses.forEach(function (exp) {
            const icon  = categoryIcons[exp.category]  || '📦';
            const color = categoryColors[exp.category] || 'rgba(148,163,184,0.15)';
            const date  = new Date(exp.expenseDate).toLocaleDateString('en-IN', {
                day: '2-digit', month: 'short', year: 'numeric'
            });
            html += `
            <div class="transaction-item">
                <div class="transaction-icon" style="background:${color};">${icon}</div>
                <div class="transaction-info">
                    <div class="t-category">${escHtml(exp.category)}</div>
                    <div class="t-date">${date} · ${escHtml(exp.paymentMode)}</div>
                </div>
                <div class="transaction-amount">-${formatCurrency(exp.amount)}</div>
            </div>`;
        });
        container.html(html);
    }

    // ── Pie Chart – Category Spending ─────────────────────────────────────────
    function renderPieChart(categoryData) {
        const ctx   = document.getElementById('pieChart');
        const keys  = Object.keys(categoryData);
        const vals  = Object.values(categoryData);

        if (keys.length === 0) {
            $('#pieEmpty').removeClass('d-none');
            $(ctx).addClass('d-none');
            return;
        }

        const COLORS = ['#ef4444','#3b82f6','#a855f7','#f59e0b',
                        '#ec4899','#10b981','#6366f1','#94a3b8'];

        if (pieChartInstance) pieChartInstance.destroy();

        pieChartInstance = new Chart(ctx, {
            type: 'doughnut',
            data: {
                labels:   keys,
                datasets: [{
                    data:            vals,
                    backgroundColor: COLORS.slice(0, keys.length),
                    borderColor:     'transparent',
                    borderWidth:     3,
                    hoverOffset:     8
                }]
            },
            options: {
                responsive:         true,
                maintainAspectRatio: false,
                cutout:             '65%',
                plugins: {
                    legend: {
                        position: 'right',
                        labels: {
                            color:     '#e2e8f0',
                            font:      { size: 11 },
                            padding:   10,
                            usePointStyle: true
                        }
                    },
                    tooltip: {
                        callbacks: {
                            label: function (ctx) {
                                const total = ctx.dataset.data.reduce((a, b) => a + b, 0);
                                const pct   = ((ctx.raw / total) * 100).toFixed(1);
                                return ` ₹${ctx.raw.toLocaleString('en-IN')} (${pct}%)`;
                            }
                        }
                    }
                }
            }
        });
    }

    // ── Bar Chart – Monthly Expense Trend ─────────────────────────────────────
    function renderBarChart(monthlyTrend) {
        const ctx    = document.getElementById('barChart');
        const labels = monthlyTrend.map(d => d.month);
        const values = monthlyTrend.map(d => d.total);

        if (barChartInstance) barChartInstance.destroy();

        barChartInstance = new Chart(ctx, {
            type: 'bar',
            data: {
                labels: labels,
                datasets: [{
                    label:           'Expenses (₹)',
                    data:            values,
                    backgroundColor: 'rgba(99,102,241,0.6)',
                    borderColor:     'rgba(99,102,241,1)',
                    borderWidth:     2,
                    borderRadius:    6,
                    hoverBackgroundColor: 'rgba(139,92,246,0.8)'
                }]
            },
            options: {
                responsive:         true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false },
                    tooltip: {
                        callbacks: {
                            label: ctx => ' ₹' + ctx.raw.toLocaleString('en-IN')
                        }
                    }
                },
                scales: {
                    x: {
                        ticks:     { color: '#94a3b8', font: { size: 11 } },
                        grid:      { color: 'rgba(255,255,255,0.05)' }
                    },
                    y: {
                        beginAtZero: true,
                        ticks:       { color: '#94a3b8', font: { size: 11 },
                                       callback: v => '₹' + v.toLocaleString('en-IN') },
                        grid:        { color: 'rgba(255,255,255,0.05)' }
                    }
                }
            }
        });
    }

    // ── Hamburger Toggle ─────────────────────────────────────────────────────
    $('#hamburger').on('click', function () {
        $('#sidebar').toggleClass('open');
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
        $.ajax({
            url:  'api/logout',
            type: 'POST',
            complete: function () {
                sessionStorage.clear();
                window.location.href = 'index.html';
            }
        });
    });

    // ── Helpers ───────────────────────────────────────────────────────────────
    function formatCurrency(val) {
        return '₹' + (val || 0).toLocaleString('en-IN', {
            minimumFractionDigits: 2, maximumFractionDigits: 2
        });
    }
    function formatNum(val) {
        return (val || 0).toLocaleString('en-IN', {
            minimumFractionDigits: 2, maximumFractionDigits: 2
        });
    }
    function escHtml(str) {
        return String(str).replace(/[&<>"']/g, s =>
            ({ '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;' })[s]);
    }

}); // end document.ready
