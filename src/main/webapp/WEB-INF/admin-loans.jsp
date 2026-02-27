<%@ page import="java.util.List" %>
<%@ page import="com.onlinebank.dao.LoanRequestDao" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    Boolean adminAuthenticated = (Boolean) request.getAttribute("adminAuthenticated");
    boolean isAdmin = adminAuthenticated != null && adminAuthenticated;
    boolean needsSetup = Boolean.TRUE.equals(request.getAttribute("needsSetup"));
    String error = (String) request.getAttribute("error");
    List<LoanRequestDao.LoanRequestView> loanRequests = (List<LoanRequestDao.LoanRequestView>) request.getAttribute("loanRequests");
    String cp = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <title>Admin - Loan Requests</title>
    <link rel="stylesheet" href="<%= cp %>/assets/css/portal.css">
</head>
<body>
<div class="container">
    <section class="shell">
        <header class="topbar">
            <div class="brand">Online Bank <small>Admin Loan Desk</small></div>
            <nav class="nav">
                <a href="<%= cp %>/">Home</a>
                <a href="<%= cp %>/login">Customer Login</a>
                <% if (isAdmin) { %>
                    <a href="<%= cp %>/admin/loans?action=logout">Admin Logout</a>
                <% } %>
            </nav>
        </header>

        <div class="page-head">
            <h1>Loan Command Center</h1>
            <p>Review all customer loan requests in one organized admin panel.</p>
        </div>

        <div class="content">
            <% if (error != null) { %><div class="msg error"><%= error %></div><% } %>

            <% if (!isAdmin) { %>
                <section class="grid-2">
                    <article class="card">
                        <h3><%= needsSetup ? "Create First Admin Account" : "Admin Sign In" %></h3>
                        <form method="post" action="<%= cp %>/admin/loans">
                            <input type="hidden" name="action" value="<%= needsSetup ? "setup" : "login" %>">

                            <label for="username">Username</label>
                            <input id="username" name="username" type="text" required>

                            <label for="password">Password</label>
                            <input id="password" name="password" type="password" required>

                            <% if (needsSetup) { %>
                                <label for="confirmPassword">Confirm Password</label>
                                <input id="confirmPassword" name="confirmPassword" type="password" required>
                                <button class="btn block" type="submit">Create Admin and Continue</button>
                            <% } else { %>
                                <button class="btn block" type="submit">Login as Admin</button>
                            <% } %>
                        </form>
                        <div class="footer-note"><%= needsSetup ? "First-time setup required. Create a secure admin account." : "Use configured staff credentials to continue." %></div>
                    </article>

                    <article class="art-card">
                        <img src="<%= cp %>/assets/graphics/loan-analytics.svg" alt="Loan admin analytics">
                    </article>
                </section>
            <% } else { %>
                <% if (loanRequests == null || loanRequests.isEmpty()) { %>
                    <section class="card"><p>No loan requests found yet.</p></section>
                <% } else { %>
                    <div class="table-wrap">
                        <table>
                            <thead>
                            <tr>
                                <th>Request ID</th>
                                <th>Customer</th>
                                <th>Email</th>
                                <th>Account No.</th>
                                <th>Loan Type</th>
                                <th>Amount</th>
                                <th>Tenure</th>
                                <th>Status</th>
                                <th>Purpose</th>
                                <th>Created At</th>
                            </tr>
                            </thead>
                            <tbody>
                            <% for (LoanRequestDao.LoanRequestView item : loanRequests) {
                                String status = item.getStatus() == null ? "PENDING" : item.getStatus();
                                String statusLower = status.trim().toLowerCase();
                                String chipClass = "pending";
                                if (statusLower.contains("approv")) {
                                    chipClass = "approved";
                                } else if (statusLower.contains("reject")) {
                                    chipClass = "rejected";
                                }
                            %>
                                <tr>
                                    <td><%= item.getId() %></td>
                                    <td><%= item.getFullName() %></td>
                                    <td><%= item.getEmail() %></td>
                                    <td><%= item.getAccountNumber() %></td>
                                    <td><%= item.getLoanType() %></td>
                                    <td>Rs <%= String.format("%.2f", item.getAmount()) %></td>
                                    <td><%= item.getTenureMonths() %> months</td>
                                    <td><span class="chip <%= chipClass %>"><%= status %></span></td>
                                    <td><%= item.getPurpose() == null || item.getPurpose().trim().isEmpty() ? "N/A" : item.getPurpose() %></td>
                                    <td><%= item.getCreatedAt() %></td>
                                </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                <% } %>
            <% } %>
        </div>
    </section>
</div>
</body>
</html>
