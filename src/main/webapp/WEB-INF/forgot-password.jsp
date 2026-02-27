<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String error = (String) request.getAttribute("error");
    String success = (String) request.getAttribute("success");
    String email = (String) request.getAttribute("email");
    if (email == null) {
        email = "";
    }
    boolean otpSent = Boolean.TRUE.equals(request.getAttribute("otpSent"));
    Object expiresObj = request.getAttribute("otpExpiresAt");
    long otpExpiresAt = 0L;
    if (expiresObj instanceof Long) {
        otpExpiresAt = (Long) expiresObj;
    }
    String cp = request.getContextPath();
    String devOtp = (String) request.getAttribute("devOtp");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Online Bank - Forgot Password</title>
    <link rel="stylesheet" href="<%= cp %>/assets/css/portal.css">
</head>
<body>
<div class="container">
    <section class="shell" data-otp-expiry="<%= otpExpiresAt %>">
        <header class="topbar">
            <div class="brand">Online Bank <small>Password Recovery</small></div>
            <nav class="nav">
                <a href="<%= cp %>/">Home</a>
                <a href="<%= cp %>/login">Login</a>
                <a href="<%= cp %>/register">Register</a>
            </nav>
        </header>

        <div class="page-head">
            <h1>Reset Password with OTP</h1>
            <p>Send OTP to your registered email and reset your password securely.</p>
        </div>

        <div class="content">
            <% if (success != null) { %><div class="msg success"><%= success %></div><% } %>
            <% if (error != null) { %><div class="msg error"><%= error %></div><% } %>
            <% if (devOtp != null) { %>
                <div class="msg success">OTP (development fallback): <strong><%= devOtp %></strong></div>
            <% } %>

            <section class="grid-2">
                <article class="card">
                    <h3>Step 1: Send OTP</h3>
                    <form method="post" action="<%= cp %>/forgot-password">
                        <input type="hidden" name="action" value="sendOtp">
                        <label for="emailSend">Registered Email</label>
                        <input id="emailSend" name="email" type="email" value="<%= email %>" placeholder="you@example.com" required>
                        <button class="btn block" type="submit">Send OTP</button>
                    </form>
                    <div id="otpTimer" class="timer"></div>
                </article>

                <article class="card">
                    <h3>Step 2: Reset Password</h3>
                    <form method="post" action="<%= cp %>/forgot-password">
                        <input type="hidden" name="action" value="resetPassword">

                        <label for="emailReset">Email</label>
                        <input id="emailReset" name="email" type="email" value="<%= email %>" required>

                        <label for="otp">OTP</label>
                        <input id="otp" name="otp" type="text" inputmode="numeric" pattern="[0-9]{6}" placeholder="6-digit OTP" required>

                        <label for="newPassword">New Password</label>
                        <input id="newPassword" name="newPassword" type="password" minlength="6" required>

                        <label for="confirmPassword">Confirm Password</label>
                        <input id="confirmPassword" name="confirmPassword" type="password" minlength="6" required>

                        <button id="resetButton" class="btn block" type="submit" <%= otpSent ? "" : "disabled" %>>Reset Password</button>
                    </form>
                </article>
            </section>

            <div class="footer-note">Back to <a href="<%= cp %>/login">Login</a></div>
        </div>
    </section>
</div>

<script>
    (function () {
        const shell = document.querySelector('.shell');
        const timerEl = document.getElementById('otpTimer');
        const resetButton = document.getElementById('resetButton');
        if (!shell || !timerEl || !resetButton) {
            return;
        }

        const KEY = 'onlinebankOtpExpiry';
        const serverExpiry = Number(shell.getAttribute('data-otp-expiry') || '0');

        if (serverExpiry > 0) {
            localStorage.setItem(KEY, String(serverExpiry));
        }

        function readExpiry() {
            const value = Number(localStorage.getItem(KEY) || '0');
            return Number.isFinite(value) ? value : 0;
        }

        function format(seconds) {
            const mins = Math.floor(seconds / 60);
            const secs = seconds % 60;
            return mins + ':' + String(secs).padStart(2, '0');
        }

        function tick() {
            const expiry = readExpiry();
            if (expiry <= 0) {
                timerEl.textContent = '';
                return;
            }

            const leftMs = expiry - Date.now();
            if (leftMs <= 0) {
                timerEl.textContent = 'OTP expired. Please generate a new OTP.';
                timerEl.classList.add('expired');
                resetButton.disabled = true;
                localStorage.removeItem(KEY);
                return;
            }

            const secondsLeft = Math.ceil(leftMs / 1000);
            timerEl.textContent = 'OTP valid for: ' + format(secondsLeft);
            timerEl.classList.remove('expired');
            resetButton.disabled = false;
            setTimeout(tick, 1000);
        }

        tick();
    })();
</script>
</body>
</html>
