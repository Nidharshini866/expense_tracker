/**
 * profile.js – Profile Management Module
 * -----------------------------------------
 * Handles:
 *  - Session check (redirect to login if not authenticated)
 *  - Fetching user profile information (GET /api/profile)
 *  - Updating user profile details (PUT /api/profile with action: 'update')
 *  - Securely changing passwords (PUT /api/profile with action: 'changePassword')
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
    loadProfile();

    // Initialize React password strength meter
    if (window.ReactUI && document.getElementById('react-strength-meter')) {
        ReactUI.mountPasswordStrength('react-strength-meter', { password: '' });
    }
    $('#newPassword').on('input', function () {
        const pwd = $(this).val();
        if (window.ReactUI) {
            ReactUI.mountPasswordStrength('react-strength-meter', { password: pwd });
        }
    });

    // ── Fetch Profile Information ──────────────────────────────────────────────
    function loadProfile() {
        $.ajax({
            url:  'api/profile',
            type: 'GET',
            success: function (res) {
                if (res.success) {
                    // Update form values
                    $('#profFullname').val(res.fullname);
                    $('#profEmail').val(res.email);

                    // Update account info display
                    $('#accountId').text('USR-' + String(res.id).padStart(4, '0'));
                    
                    const regDate = formatDate(res.createdAt);
                    const memberSinceDate = formatMemberSince(res.createdAt);
                    $('#registeredOn').text(regDate);
                    $('#memberSince').text(memberSinceDate);

                    // Update profile page avatar
                    $('#profileAvatar').text(res.fullname.charAt(0).toUpperCase());

                    // Sync in sessionStorage in case they were updated elsewhere
                    sessionStorage.setItem('fullname', res.fullname);
                    sessionStorage.setItem('email',    res.email);
                    initSidebar();
                } else {
                    showToast('Failed to load user profile.', 'error');
                }
            },
            error: function (xhr) {
                if (xhr.status === 401) {
                    sessionStorage.clear();
                    window.location.href = 'index.html';
                } else {
                    showToast('Error retrieving profile details.', 'error');
                }
            }
        });
    }

    // ── Update Profile Submission ─────────────────────────────────────────────
    $('#profileForm').on('submit', function (e) {
        e.preventDefault();

        const fullname = $('#profFullname').val().trim();
        const email    = $('#profEmail').val().trim();

        // Validation
        if (!fullname || !email) {
            showToast('All fields are required.', 'error');
            return;
        }
        if (fullname.length < 2) {
            showToast('Full name must be at least 2 characters.', 'error');
            return;
        }
        if (!/^[\w.-]+@[\w.-]+\.[a-zA-Z]{2,}$/.test(email)) {
            showToast('Please enter a valid email address.', 'error');
            return;
        }

        $.ajax({
            url:         'api/profile',
            type:        'PUT',
            contentType: 'application/json',
            data:        JSON.stringify({ action: 'update', fullname: fullname, email: email }),
            success: function (res) {
                if (res.success) {
                    showToast(res.message, 'success');
                    // Store changes in sessionStorage
                    sessionStorage.setItem('fullname', fullname);
                    sessionStorage.setItem('email',    email);
                    // Update layout displays
                    initSidebar();
                    $('#profileAvatar').text(fullname.charAt(0).toUpperCase());
                } else {
                    showToast(res.message, 'error');
                }
            },
            error: function () {
                showToast('Failed to update profile.', 'error');
            }
        });
    });

    // ── Change Password Submission ────────────────────────────────────────────
    $('#passwordForm').on('submit', function (e) {
        e.preventDefault();

        const oldPassword = $('#oldPassword').val();
        const newPassword = $('#newPassword').val();
        const confirmPassword = $('#confirmPassword').val();

        // Validation
        if (!oldPassword || !newPassword || !confirmPassword) {
            showToast('All fields are required.', 'error');
            return;
        }
        if (newPassword.length < 6) {
            showToast('New password must be at least 6 characters.', 'error');
            return;
        }
        if (newPassword !== confirmPassword) {
            showToast('New passwords do not match.', 'error');
            return;
        }

        $.ajax({
            url:         'api/profile',
            type:        'PUT',
            contentType: 'application/json',
            data:        JSON.stringify({
                action: 'changePassword',
                oldPassword: oldPassword,
                newPassword: newPassword
            }),
            success: function (res) {
                if (res.success) {
                    showToast(res.message, 'success');
                    // Reset fields
                    $('#oldPassword').val('');
                    $('#newPassword').val('');
                    $('#confirmPassword').val('');
                    if (window.ReactUI) {
                        ReactUI.mountPasswordStrength('react-strength-meter', { password: '' });
                    }
                } else {
                    showToast(res.message, 'error');
                }
            },
            error: function () {
                showToast('Failed to change password.', 'error');
            }
        });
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
    function formatDate(dateStr) {
        if (!dateStr) return '–';
        // Accepts DB style "yyyy-MM-dd HH:mm:ss" or ISO string
        return new Date(dateStr.replace(' ', 'T')).toLocaleDateString('en-IN', {
            day: '2-digit', month: 'long', year: 'numeric'
        });
    }

    function formatMemberSince(dateStr) {
        if (!dateStr) return '–';
        return new Date(dateStr.replace(' ', 'T')).toLocaleDateString('en-IN', {
            month: 'long', year: 'numeric'
        });
    }

    function escHtml(str) {
        return String(str || '').replace(/[&<>"']/g, s =>
            ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[s]);
    }

});
