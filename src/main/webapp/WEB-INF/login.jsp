<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String error = (String) request.getAttribute("error");
    boolean registered = "1".equals(request.getParameter("registered"));
    boolean reset = "1".equals(request.getParameter("reset"));
    String cp = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <title>Online Bank - Login</title>
    <link rel="stylesheet" href="<%= cp %>/assets/css/portal.css">
</head>
<body>
<div class="container">
    <section class="shell">
        <header class="topbar">
            <div class="brand">Online Bank <small>Customer Access Zone</small></div>
            <nav class="nav">
                <a href="<%= cp %>/">Home</a>
                <a class="active" href="<%= cp %>/login">Login</a>
                <a href="<%= cp %>/register">Register</a>
                <a href="<%= cp %>/admin/loans">Admin Desk</a>
            </nav>
        </header>

        <div class="page-head">
            <h1>Secure Customer Sign In</h1>
            <p>Login to access your dashboard, loan requests, and account settings.</p>
        </div>

        <div class="content">
            <div class="grid-2">
                <section class="card">
                    <% if (registered) { %><div class="msg success">Registration successful. Please login.</div><% } %>
                    <% if (reset) { %><div class="msg success">Password reset successful. Login with your new password.</div><% } %>
                    <% if (error != null) { %><div class="msg error"><%= error %></div><% } %>

                    <form method="post" action="<%= cp %>/login">
                        <label for="email">Email Address</label>
                        <input id="email" name="email" type="email" placeholder="you@example.com" required>

                        <label for="password">Password</label>
                        <input id="password" name="password" type="password" placeholder="Enter password" required>

                        <button class="btn block" type="submit">Login Securely</button>
                    </form>

                    <div class="footer-note">
                        New customer? <a href="<%= cp %>/register">Create account</a> | <a href="<%= cp %>/forgot-password">Forgot password?</a>
                    </div>
                </section>

                <aside class="art-card">
                    <img src="<%= cp %>/assets/graphics/security-lock.svg" alt="Portal security illustration">
                </aside>
            </div>

            <section class="grid-3 section-gap">
                <article class="card"><h3>One Login</h3><p>Single entry point for all customer actions.</p></article>
                <article class="card"><h3>OTP Recovery</h3><p>Quick password reset with secure OTP verification.</p></article>
                <article class="card"><h3>Clean Layout</h3><p>Organized structure for smooth demos and usage.</p></article>
            </section>
        </div>
    </section>
</div>
</body>
</html>
