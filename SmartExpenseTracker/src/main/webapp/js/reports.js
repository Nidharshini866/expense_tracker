/**
 * reports.js – Reports & Analytics Module
 * ----------------------------------------
 * Handles:
 *  - Session check (redirect to login if not authenticated)
 *  - AJAX call to GET /api/reports for data aggregation
 *  - Rendering overall/monthly savings statistics cards
 *  - Rendering Pie (Doughnut) Chart with custom legends for categories
 *  - Rendering Bar Chart showing 6-month expense trend
 *  - Rendering Monthly summary table with relative progress bars
 *  - Sidebar user info + logout
 *
 * Technologies: jQuery, AJAX, Chart.js 4
 */

$(document).ready(function () {

    // ── Session Guard ─────────────────────────────────────────────────────────
    if (sessionStorage.getItem('loggedIn') !== 'true') {
        window.location.href = 'index.html';
        return;
    }

    // Global chart instances to destroy/recreate cleanly
    let pieChartInstance = null;
    let barChartInstance = null;

    // Category Styling Dictionary for visuals
    const CATEGORY_MAP = {
        'Food':          { icon: '🍔', color: '#ef4444', bg: 'rgba(239,68,68,0.1)' },
        'Transport':     { icon: '🚗', color: '#3b82f6', bg: 'rgba(59,130,246,0.1)' },
        'Shopping':      { icon: '🛒', color: '#a855f7', bg: 'rgba(168,85,247,0.1)' },
        'Bills':         { icon: '📋', color: '#f59e0b', bg: 'rgba(245,158,11,0.1)' },
        'Entertainment': { icon: '🎬', color: '#ec4899', bg: 'rgba(236,72,153,0.1)' },
        'Health':        { icon: '💊', color: '#10b981', bg: 'rgba(16,185,129,0.1)' },
        'Education':     { icon: '📚', color: '#6366f1', bg: 'rgba(99,102,241,0.1)' },
        'Others':        { icon: '📦', color: '#94a3b8', bg: 'rgba(148,163,184,0.1)' }
    };

    // ── Initialize ─────────────────────────────────────────────────────────────
    initSidebar();
    loadReports();

    // ── Fetch Report Data ──────────────────────────────────────────────────────
    function loadReports() {
        $.ajax({
            url:  'api/reports',
            type: 'GET',
            success: function (data) {
                if (!data.success) {
                    sessionStorage.clear();
                    window.location.href = 'index.html';
                    return;
                }
                populateSavingsCards(data);
                renderPieChart(data.categoryData);
                renderBarChart(data.monthlyTrend);
                renderMonthlyTable(data.monthlyTrend);
            },
            error: function (xhr) {
                if (xhr.status === 401) {
                    sessionStorage.clear();
                    window.location.href = 'index.html';
                } else {
                    showToast('Failed to load reports data.', 'error');
                }
            }
        });
    }

    // ── Populate Savings Statistics Cards ─────────────────────────────────────
    function populateSavingsCards(data) {
        $('#rptTotalIncome').text(formatCurrency(data.totalIncome));
        $('#rptTotalExpenses').text(formatCurrency(data.totalExpenses));

        // Total Savings Card
        const savingsEl = $('#rptTotalSavings');
        savingsEl.text(formatCurrency(Math.abs(data.totalSavings)));
        if (data.totalSavings >= 0) {
            savingsEl.removeClass('negative').addClass('positive').parent().find('.label').text('Total Savings');
        } else {
            savingsEl.removeClass('positive').addClass('negative').parent().find('.label').text('Total Deficit');
        }

        // Monthly Savings Card
        const mSavingsEl = $('#rptMonthlySavings');
        mSavingsEl.text(formatCurrency(Math.abs(data.monthlySavings)));
        if (data.monthlySavings >= 0) {
            mSavingsEl.removeClass('negative').addClass('positive').parent().find('.label').text('Monthly Savings');
        } else {
            mSavingsEl.removeClass('positive').addClass('negative').parent().find('.label').text('Monthly Deficit');
        }
    }

    // ── Render Pie (Doughnut) Chart and Category Legend ─────────────────────────
    function renderPieChart(categoryData) {
        const ctx  = document.getElementById('pieChart');
        const keys = Object.keys(categoryData);
        const vals = Object.values(categoryData);

        const legendContainer = $('#categoryLegend');
        legendContainer.empty();

        if (keys.length === 0) {
            $('#pieEmpty').removeClass('d-none');
            $(ctx).addClass('d-none');
            return;
        }

        $('#pieEmpty').addClass('d-none');
        $(ctx).removeClass('d-none');

        const totalSpent = vals.reduce((a, b) => a + b, 0);

        // Map slice colors
        const chartColors = keys.map(k => (CATEGORY_MAP[k] ? CATEGORY_MAP[k].color : '#94a3b8'));

        if (pieChartInstance) pieChartInstance.destroy();

        pieChartInstance = new Chart(ctx, {
            type: 'doughnut',
            data: {
                labels: keys,
                datasets: [{
                    data: vals,
                    backgroundColor: chartColors,
                    borderColor: 'transparent',
                    borderWidth: 2,
                    hoverOffset: 6
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: '65%',
                plugins: {
                    legend: { display: false }, // we render custom legend below
                    tooltip: {
                        callbacks: {
                            label: function (ctx) {
                                const val = ctx.raw;
                                const pct = ((val / totalSpent) * 100).toFixed(1);
                                return ` ₹${val.toLocaleString('en-IN')} (${pct}%)`;
                            }
                        }
                    }
                }
            }
        });

        // Custom Rich Legend rendering
        let legendHtml = '<div class="row g-2">';
        keys.forEach((cat, idx) => {
            const val = vals[idx];
            const pct = ((val / totalSpent) * 100).toFixed(1);
            const style = CATEGORY_MAP[cat] || { icon: '📦', color: '#94a3b8', bg: 'rgba(148,163,184,0.1)' };

            legendHtml += `
                <div class="col-6 col-sm-4 col-md-6 col-xl-4">
                    <div style="background:${style.bg}; border-left: 3px solid ${style.color};
                                border-radius:6px; padding:0.4rem 0.6rem; display:flex; flex-direction:column; gap:2px;">
                        <span style="font-weight:600; color:var(--text-primary); font-size:0.8rem; display:flex; align-items:center; gap:4px;">
                            <span>${style.icon}</span> <span>${escHtml(cat)}</span>
                        </span>
                        <span style="font-weight:700; font-size:0.85rem; color:${style.color};">
                            ₹${val.toLocaleString('en-IN')}
                        </span>
                        <span style="font-size:0.68rem; color:var(--text-muted);">
                            ${pct}% of spending
                        </span>
                    </div>
                </div>`;
        });
        legendHtml += '</div>';
        legendContainer.html(legendHtml);
    }

    // ── Render Monthly Expense Bar Chart ───────────────────────────────────────
    function renderBarChart(monthlyTrend) {
        const ctx = document.getElementById('barChart');
        const labels = monthlyTrend.map(d => d.month);
        const values = monthlyTrend.map(d => d.total);

        if (labels.length === 0) {
            $('#barEmpty').removeClass('d-none');
            $(ctx).addClass('d-none');
            return;
        }

        $('#barEmpty').addClass('d-none');
        $(ctx).removeClass('d-none');

        if (barChartInstance) barChartInstance.destroy();

        barChartInstance = new Chart(ctx, {
            type: 'bar',
            data: {
                labels: labels,
                datasets: [{
                    label: 'Expenses (₹)',
                    data: values,
                    backgroundColor: 'rgba(99,102,241,0.5)',
                    borderColor: 'rgba(99,102,241,0.9)',
                    borderWidth: 2,
                    borderRadius: 6,
                    hoverBackgroundColor: 'rgba(139,92,246,0.7)',
                    hoverBorderColor: 'rgba(139,92,246,0.9)'
                }]
            },
            options: {
                responsive: true,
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
                        ticks: { color: '#94a3b8', font: { size: 10 } },
                        grid: { color: 'rgba(255,255,255,0.04)' }
                    },
                    y: {
                        beginAtZero: true,
                        ticks: { color: '#94a3b8', font: { size: 10 },
                                 callback: v => '₹' + v.toLocaleString('en-IN') },
                        grid: { color: 'rgba(255,255,255,0.04)' }
                    }
                }
            }
        });
    }

    // ── Render Monthly Summary Table ──────────────────────────────────────────
    function renderMonthlyTable(monthlyTrend) {
        const tbody = $('#monthlyReportTable');
        if (monthlyTrend.length === 0) {
            tbody.html(`
                <tr><td colspan="3">
                    <div class="empty-state">
                        <div class="empty-icon">📋</div>
                        <h4>No summary records found</h4>
                        <p>Records appear here once expenses are saved.</p>
                    </div>
                </td></tr>`);
            return;
        }

        // Get max value to represent the 100% relative progress bar
        const maxExpense = Math.max(...monthlyTrend.map(d => d.total));

        let html = '';
        // Display in chronological order
        monthlyTrend.forEach(row => {
            const percentage = maxExpense > 0 ? (row.total / maxExpense) * 100 : 0;
            html += `
                <tr>
                    <td style="font-weight:600; color:var(--text-primary);">${escHtml(row.month)}</td>
                    <td style="font-weight:700; color:var(--danger);">${formatCurrency(row.total)}</td>
                    <td style="width:50%;">
                        <div class="d-flex align-items-center gap-3">
                            <div class="progress-custom" style="height:8px; flex:1;">
                                <div class="progress-bar-custom" style="width:${percentage}%;
                                     background:linear-gradient(90deg, var(--primary), var(--accent));"></div>
                            </div>
                            <span style="font-size:0.75rem; color:var(--text-muted); font-weight:600; min-width:35px; text-align:right;">
                                ${percentage.toFixed(0)}%
                            </span>
                        </div>
                    </td>
                </tr>`;
        });
        tbody.html(html);
    }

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

    // ── Toast Notifications ───────────────────────────────────────────────────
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

    // ── Helpers ───────────────────────────────────────────────────────────────
    function formatCurrency(val) {
        return '₹' + (val || 0).toLocaleString('en-IN', {
            minimumFractionDigits: 2, maximumFractionDigits: 2
        });
    }

    function escHtml(str) {
        return String(str || '').replace(/[&<>"']/g, s =>
            ({ '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;' })[s]);
    }

});
