<%@ page import="com.onlinebank.model.User" %>
<%@ page import="java.util.List" %>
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

    String success = (String) request.getAttribute("success");
    String error = (String) request.getAttribute("error");
    List<User> allUsers = (List<User>) request.getAttribute("allUsers");
    Integer totalUsers = (Integer) request.getAttribute("totalUsers");
    Integer totalVisits = (Integer) request.getAttribute("totalVisits");
    String cp = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <title>Online Bank - Dashboard</title>
    <link rel="stylesheet" href="<%= cp %>/assets/css/portal.css">
</head>
<body>
<div class="container">
    <section class="shell">
        <header class="topbar">
            <div class="brand">Online Bank <small>Customer Workspace</small></div>
            <nav class="nav">
                <a class="active" href="<%= cp %>/dashboard">Dashboard</a>
                <a href="<%= cp %>/loan-request">Loan Request</a>
                <a href="<%= cp %>/change-password">Change Password</a>
                <a href="<%= cp %>/admin/loans">Admin Panel</a>
                <a href="<%= cp %>/logout">Logout</a>
            </nav>
        </header>

        <div class="page-head">
            <h1>Welcome, <%= user.getFullName() %></h1>
            <p>View account details, submit loans, and manage your account security in one place.</p>
        </div>

        <div class="content">
            <% if (success != null) { %><div class="msg success"><%= success %></div><% } %>
            <% if (error != null) { %><div class="msg error"><%= error %></div><% } %>

            <section class="grid-4">
                <article class="card kv"><div class="k">Account Number</div><div class="v"><%= user.getAccountNumber() %></div></article>
                <article class="card kv"><div class="k">Current Balance</div><div class="v">Rs <%= String.format("%.2f", user.getBalance()) %></div></article>
                <article class="card kv"><div class="k">Email</div><div class="v"><%= user.getEmail() %></div></article>
                <article class="card kv"><div class="k">Customer ID</div><div class="v"><%= user.getId() %></div></article>
            </section>

            <section class="grid-2 section-gap">
                <article class="card kv"><div class="k">Total Users</div><div class="v"><%= totalUsers == null ? 0 : totalUsers %></div></article>
                <article class="card kv"><div class="k">Total User Visits</div><div class="v"><%= totalVisits == null ? 0 : totalVisits %></div></article>
            </section>

            <section class="card section-gap">
                <h3>All User Visit Data</h3>
                <div style="overflow-x:auto;">
                    <table style="width:100%; border-collapse: collapse;">
                        <thead>
                        <tr>
                            <th style="text-align:left; padding:10px; border-bottom:1px solid #ddd;">ID</th>
                            <th style="text-align:left; padding:10px; border-bottom:1px solid #ddd;">Name</th>
                            <th style="text-align:left; padding:10px; border-bottom:1px solid #ddd;">Email</th>
                            <th style="text-align:left; padding:10px; border-bottom:1px solid #ddd;">Account Number</th>
                            <th style="text-align:left; padding:10px; border-bottom:1px solid #ddd;">Balance</th>
                            <th style="text-align:left; padding:10px; border-bottom:1px solid #ddd;">Visit Count</th>
                            <th style="text-align:left; padding:10px; border-bottom:1px solid #ddd;">Last Visit</th>
                        </tr>
                        </thead>
                        <tbody>
                        <% if (allUsers != null && !allUsers.isEmpty()) { %>
                            <% for (User row : allUsers) { %>
                                <tr>
                                    <td style="padding:10px; border-bottom:1px solid #eee;"><%= row.getId() %></td>
                                    <td style="padding:10px; border-bottom:1px solid #eee;"><%= row.getFullName() %></td>
                                    <td style="padding:10px; border-bottom:1px solid #eee;"><%= row.getEmail() %></td>
                                    <td style="padding:10px; border-bottom:1px solid #eee;"><%= row.getAccountNumber() %></td>
                                    <td style="padding:10px; border-bottom:1px solid #eee;">Rs <%= String.format("%.2f", row.getBalance()) %></td>
                                    <td style="padding:10px; border-bottom:1px solid #eee;"><%= row.getLoginCount() %></td>
                                    <td style="padding:10px; border-bottom:1px solid #eee;"><%= row.getLastLoginAt() == null ? "-" : row.getLastLoginAt() %></td>
                                </tr>
                            <% } %>
                        <% } else { %>
                            <tr>
                                <td colspan="7" style="padding:10px;">No user data available.</td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            </section>

            <section class="grid-2 section-gap">
                <article class="card">
                    <h3>Loan Request Module</h3>
                    <p>Submit loan type, amount, tenure, and purpose for review.</p>
                    <div class="btn-row"><a class="btn" href="<%= cp %>/loan-request">Open Loan Request</a></div>
                </article>
                <article class="card">
                    <h3>Password and Security</h3>
                    <p>Change your password and keep your account protected.</p>
                    <div class="btn-row"><a class="btn secondary" href="<%= cp %>/change-password">Open Security Settings</a></div>
                </article>
            </section>

            <section class="grid-2 section-gap dashboard-art">
                <article class="art-card"><img src="<%= cp %>/assets/graphics/loan-analytics.svg" alt="Loan analytics"></article>
                <article class="art-card"><img src="<%= cp %>/assets/graphics/security-lock.svg" alt="Security"></article>
            </section>
        </div>
    </section>
</div>
</body>
</html>
