<%@ page import="com.onlinebank.model.User" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    User user = (User) request.getAttribute("user");
    if (user == null && session != null) {
        user = (User) session.getAttribute("user");
    }
    if (user == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }

    String success = null;
    String error = null;
    if (session != null) {
        success = (String) session.getAttribute("flashSuccess");
        error = (String) session.getAttribute("flashError");
        session.removeAttribute("flashSuccess");
        session.removeAttribute("flashError");
    }
    String cp = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <title>Change Password - Online Bank</title>
    <link rel="stylesheet" href="<%= cp %>/assets/css/portal.css">
</head>
<body>
<div class="container">
    <section class="shell">
        <header class="topbar">
            <div class="brand">Online Bank <small>Security Settings</small></div>
            <nav class="nav">
                <a href="<%= cp %>/dashboard">Dashboard</a>
                <a href="<%= cp %>/loan-request">Loan Request</a>
                <a class="active" href="<%= cp %>/change-password">Change Password</a>
                <a href="<%= cp %>/admin/loans">Admin Panel</a>
                <a href="<%= cp %>/logout">Logout</a>
            </nav>
        </header>

        <div class="page-head">
            <h1>Update Password</h1>
            <p>Change your password to keep your account secure.</p>
        </div>

        <div class="content">
            <div class="grid-2">
                <section class="card">
                    <% if (success != null) { %><div class="msg success"><%= success %></div><% } %>
                    <% if (error != null) { %><div class="msg error"><%= error %></div><% } %>

                    <form method="post" action="<%= cp %>/change-password">
                        <label for="currentPassword">Current Password</label>
                        <input id="currentPassword" name="currentPassword" type="password" required>

                        <label for="newPassword">New Password</label>
                        <input id="newPassword" name="newPassword" type="password" minlength="6" required>

                        <label for="confirmPassword">Confirm New Password</label>
                        <input id="confirmPassword" name="confirmPassword" type="password" minlength="6" required>

                        <button class="btn block" type="submit">Update Password</button>
                    </form>
                </section>

                <aside class="art-card">
                    <img src="<%= cp %>/assets/graphics/security-lock.svg" alt="Password protection visual">
                </aside>
            </div>
        </div>
    </section>
</div>
</body>
</html>
