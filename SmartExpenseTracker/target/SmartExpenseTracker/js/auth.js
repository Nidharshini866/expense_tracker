/**
 * auth.js – Authentication Module (Login & Registration)
 * -------------------------------------------------------
 * Handles:
 *  - Login form submission via AJAX (POST /api/login)
 *  - Registration form submission via AJAX (POST /api/register)
 *  - Password show/hide toggle
 *  - Password strength indicator (register page)
 *  - Redirect to dashboard on successful login
 *
 * Technologies: jQuery, AJAX, Bootstrap 5
 */

$(document).ready(function () {

    // ── Redirect if already logged in ────────────────────────────────────────
    // Check session storage for quick redirect (not a security check—server validates)
    if (sessionStorage.getItem('loggedIn') === 'true' &&
        (window.location.pathname.endsWith('index.html') ||
            window.location.pathname.endsWith('register.html') ||
            window.location.pathname === '/' ||
            window.location.pathname.endsWith('/SmartExpenseTracker/'))) {
        window.location.href = 'dashboard.html';
        return;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  LOGIN PAGE
    // ══════════════════════════════════════════════════════════════════════════

    // ── Toggle password visibility ────────────────────────────────────────────
    $('#togglePassword').on('click', function () {
        const pwdInput = $('#loginPassword');
        const eyeIcon = $('#eyeIcon');
        if (pwdInput.attr('type') === 'password') {
            pwdInput.attr('type', 'text');
            eyeIcon.removeClass('bi-eye').addClass('bi-eye-slash');
        } else {
            pwdInput.attr('type', 'password');
            eyeIcon.removeClass('bi-eye-slash').addClass('bi-eye');
        }
    });

    // ── Login Form Submit ─────────────────────────────────────────────────────
    $('#loginForm').on('submit', function (e) {
        e.preventDefault();

        const email = $('#loginEmail').val().trim();
        const password = $('#loginPassword').val().trim();
        const $error = $('#loginError');

        // Client-side validation
        if (!email || !password) {
            showLoginError('bekkusatti');
            return;
        }
        if (!/^[\w.-]+@[\w.-]+\.[a-zA-Z]{2,}$/.test(email)) {
            showLoginError('Please enter a valid email address.');
            return;
        }

        // Show loading state
        setLoginLoading(true);
        $error.addClass('d-none');

        // AJAX call to backend LoginServlet
        $.ajax({
            url: 'api/login',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ email, password }),
            success: function (response) {
                if (response.success) {
                    // Store session info for quick access
                    sessionStorage.setItem('loggedIn', 'true');
                    sessionStorage.setItem('userId', response.user.id);
                    sessionStorage.setItem('fullname', response.user.fullname);
                    sessionStorage.setItem('email', response.user.email);

                    // Brief success feedback, then redirect
                    showLoginSuccess();
                    setTimeout(() => { window.location.href = 'dashboard.html'; }, 600);
                } else {
                    setLoginLoading(false);
                    showLoginError(response.message || 'Login failed. Please try again.');
                }
            },
            error: function (xhr) {
                setLoginLoading(false);
                const msg = xhr.responseJSON ? xhr.responseJSON.message : 'Server error. Please try again.';
                showLoginError(msg);
            }
        });
    });

    function showLoginError(msg) {
        $('#loginError').removeClass('d-none').html('<i class="bi bi-exclamation-circle me-2"></i>' + msg);
    }

    function showLoginSuccess() {
        $('#loginBtn').html('<i class="bi bi-check-lg me-2"></i>Success! Redirecting...')
            .css({ background: 'linear-gradient(135deg,#10b981,#059669)', cursor: 'default' });
    }

    function setLoginLoading(loading) {
        if (loading) {
            $('#loginBtnText').addClass('d-none');
            $('#loginSpinner').removeClass('d-none');
            $('#loginBtn').prop('disabled', true);
        } else {
            $('#loginBtnText').removeClass('d-none');
            $('#loginSpinner').addClass('d-none');
            $('#loginBtn').prop('disabled', false);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  REGISTER PAGE
    // ══════════════════════════════════════════════════════════════════════════

    // ── Toggle register password visibility ───────────────────────────────────
    $('#toggleRegPassword').on('click', function () {
        const pwdInput = $('#regPassword');
        const eyeIcon = $('#regEyeIcon');
        if (pwdInput.attr('type') === 'password') {
            pwdInput.attr('type', 'text');
            eyeIcon.removeClass('bi-eye').addClass('bi-eye-slash');
        } else {
            pwdInput.attr('type', 'password');
            eyeIcon.removeClass('bi-eye-slash').addClass('bi-eye');
        }
    });

    // Initialize empty React strength meter if we are on the register page
    if (window.ReactUI && document.getElementById('react-strength-meter')) {
        ReactUI.mountPasswordStrength('react-strength-meter', { password: '' });
    }

    // ── Password Strength Indicator ───────────────────────────────────────────
    $('#regPassword').on('input', function () {
        const pwd = $(this).val();
        if (window.ReactUI) {
            ReactUI.mountPasswordStrength('react-strength-meter', { password: pwd });
        }
    });

    // ── Registration Form Submit ───────────────────────────────────────────────
    $('#registerForm').on('submit', function (e) {
        e.preventDefault();

        const fullname = $('#regFullname').val().trim();
        const email = $('#regEmail').val().trim();
        const password = $('#regPassword').val().trim();
        const confirm = $('#regConfirm').val().trim();

        // Client-side validation
        if (!fullname || !email || !password || !confirm) {
            showRegMessage('All fields are required.', 'danger');
            return;
        }
        if (fullname.length < 2) {
            showRegMessage('Full name must be at least 2 characters.', 'danger');
            return;
        }
        if (!/^[\w.-]+@[\w.-]+\.[a-zA-Z]{2,}$/.test(email)) {
            showRegMessage('Please enter a valid email address.', 'danger');
            return;
        }
        if (password.length < 6) {
            showRegMessage('Password must be at least 6 characters.', 'danger');
            return;
        }
        if (password !== confirm) {
            showRegMessage('Passwords do not match.', 'danger');
            return;
        }

        // Show loading
        setRegLoading(true);

        // AJAX call to RegisterServlet
        $.ajax({
            url: 'api/register',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ fullname, email, password }),
            success: function (response) {
                setRegLoading(false);
                if (response.success) {
                    showRegMessage(response.message + ' Redirecting to login...', 'success');
                    setTimeout(() => { window.location.href = 'index.html'; }, 2000);
                } else {
                    showRegMessage(response.message, 'danger');
                }
            },
            error: function (xhr) {
                setRegLoading(false);
                const msg = xhr.responseJSON ? xhr.responseJSON.message : 'Server error. Please try again.';
                showRegMessage(msg, 'danger');
            }
        });
    });

    function showRegMessage(msg, type) {
        const icon = type === 'success' ? 'bi-check-circle' : 'bi-exclamation-circle';
        const styles = type === 'success'
            ? 'background:rgba(16,185,129,0.15); border-color:rgba(16,185,129,0.3); color:#34d399;'
            : 'background:rgba(239,68,68,0.15); border-color:rgba(239,68,68,0.3); color:#f87171;';
        $('#regMessage')
            .removeClass('d-none')
            .attr('style', styles + ' border-radius:10px; font-size:0.85rem;')
            .html('<i class="bi ' + icon + ' me-2"></i>' + msg);
    }

    function setRegLoading(loading) {
        if (loading) {
            $('#registerBtnText').addClass('d-none');
            $('#registerSpinner').removeClass('d-none');
            $('#registerBtn').prop('disabled', true);
        } else {
            $('#registerBtnText').removeClass('d-none');
            $('#registerSpinner').addClass('d-none');
            $('#registerBtn').prop('disabled', false);
        }
    }

}); // end document.ready
