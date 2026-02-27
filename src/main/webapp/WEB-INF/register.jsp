<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String error = (String) request.getAttribute("error");
    String fullNameVal = request.getParameter("fullName") == null ? "" : request.getParameter("fullName");
    String emailVal = request.getParameter("email") == null ? "" : request.getParameter("email");
    String balanceVal = request.getParameter("balance") == null ? "" : request.getParameter("balance");
    String accountNumberVal = request.getParameter("accountNumber") == null ? "" : request.getParameter("accountNumber");
    String cp = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <title>Online Bank - Register</title>
    <link rel="stylesheet" href="<%= cp %>/assets/css/portal.css">
</head>
<body>
<div class="container">
    <section class="shell">
        <header class="topbar">
            <div class="brand">Online Bank <small>Customer Onboarding</small></div>
            <nav class="nav">
                <a href="<%= cp %>/">Home</a>
                <a href="<%= cp %>/login">Login</a>
                <a class="active" href="<%= cp %>/register">Register</a>
            </nav>
        </header>

        <div class="page-head">
            <h1>Create New Account</h1>
            <p>Register once to access your dashboard, security settings, and loan services.</p>
        </div>

        <div class="content">
            <div class="grid-2">
                <section class="card">
                    <% if (error != null) { %><div class="msg error"><%= error %></div><% } %>

                    <form method="post" action="<%= cp %>/register">
                        <div class="form-grid">
                            <div>
                                <label for="fullName">Full Name</label>
                                <input id="fullName" name="fullName" type="text" placeholder="Ravi Kumar" value="<%= fullNameVal %>" required>
                            </div>

                            <div>
                                <label for="email">Email</label>
                                <input id="email" name="email" type="email" placeholder="ravi@example.com" value="<%= emailVal %>" required>
                            </div>

                            <div>
                                <label for="password">Password</label>
                                <input id="password" name="password" type="password" placeholder="Enter password" required>
                            </div>

                            <div>
                                <label for="accountNumber">Account Number</label>
                                <input id="accountNumber" name="accountNumber" type="text" inputmode="numeric" pattern="[0-9]{6,18}" placeholder="6 to 18 digits" value="<%= accountNumberVal %>" required>
                            </div>

                            <div class="span-all">
                                <label for="balance">Opening Balance</label>
                                <input id="balance" name="balance" type="number" step="0.01" placeholder="1000.00" value="<%= balanceVal %>" required>
                            </div>
                        </div>

                        <button class="btn block" type="submit">Create Account</button>
                    </form>

                    <div class="footer-note">Already registered? <a href="<%= cp %>/login">Login</a> | <a href="<%= cp %>/forgot-password">Forgot password?</a></div>
                </section>

                <aside class="art-card">
                    <img src="<%= cp %>/assets/graphics/hero-dashboard.svg" alt="Onboarding and dashboard illustration">
                </aside>
            </div>
        </div>
    </section>
</div>
</body>
</html>
