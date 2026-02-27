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
    String warning = null;
    if (session != null) {
        success = (String) session.getAttribute("flashSuccess");
        error = (String) session.getAttribute("flashError");
        warning = (String) session.getAttribute("flashWarning");
        session.removeAttribute("flashSuccess");
        session.removeAttribute("flashError");
        session.removeAttribute("flashWarning");
    }
    String cp = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <title>Loan Request - Online Bank</title>
    <link rel="stylesheet" href="<%= cp %>/assets/css/portal.css">
</head>
<body>
<div class="container">
    <section class="shell">
        <header class="topbar">
            <div class="brand">Online Bank <small>Loan Application Module</small></div>
            <nav class="nav">
                <a href="<%= cp %>/dashboard">Dashboard</a>
                <a class="active" href="<%= cp %>/loan-request">Loan Request</a>
                <a href="<%= cp %>/change-password">Change Password</a>
                <a href="<%= cp %>/admin/loans">Admin Panel</a>
                <a href="<%= cp %>/logout">Logout</a>
            </nav>
        </header>

        <div class="page-head">
            <h1>Submit Loan Request</h1>
            <p>Fill in your loan details for quick admin review.</p>
        </div>

        <div class="content">
            <div class="grid-2">
                <section class="card">
                    <% if (success != null) { %><div class="msg success"><%= success %></div><% } %>
                    <% if (warning != null) { %><div class="msg error"><%= warning %></div><% } %>
                    <% if (error != null) { %><div class="msg error"><%= error %></div><% } %>

                    <form method="post" action="<%= cp %>/loan-request">
                        <label for="loanType">Loan Type</label>
                        <select id="loanType" name="loanType" required>
                            <option value="">Select loan type</option>
                            <option value="Home Loan">Home Loan</option>
                            <option value="Car Loan">Car Loan</option>
                            <option value="Education Loan">Education Loan</option>
                            <option value="Personal Loan">Personal Loan</option>
                            <option value="Business Loan">Business Loan</option>
                        </select>

                        <label for="amount">Loan Amount (Rs)</label>
                        <input id="amount" name="amount" type="number" min="1" step="0.01" required>

                        <label for="tenureMonths">Tenure (Months)</label>
                        <input id="tenureMonths" name="tenureMonths" type="number" min="1" required>

                        <label for="purpose">Purpose</label>
                        <textarea id="purpose" name="purpose" placeholder="Reason for loan"></textarea>

                        <button class="btn block" type="submit">Submit Loan Request</button>
                    </form>
                </section>

                <aside class="art-card">
                    <img src="<%= cp %>/assets/graphics/loan-analytics.svg" alt="Loan request analytics visual">
                </aside>
            </div>

            <section class="grid-3 section-gap">
                <article class="card"><h3>Home Loan</h3><p>For buying or building residential property.</p></article>
                <article class="card"><h3>Car Loan</h3><p>For new or used vehicle financing.</p></article>
                <article class="card"><h3>Business Loan</h3><p>For business growth and working capital.</p></article>
            </section>
        </div>
    </section>
</div>
</body>
</html>
