<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String cp = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Online Bank | Personal Banking</title>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%= cp %>/assets/css/portal.css">
    <style>
        :root {
            --ob-blue-900: #0a2f63;
            --ob-blue-700: #12498f;
            --ob-blue-100: #eaf2ff;
            --ob-red-600: #d72638;
            --ob-red-500: #ef3340;
            --ob-text: #132238;
            --ob-muted: #5e708a;
            --ob-border: #d8e3f2;
            --ob-bg: #f3f6fb;
            --ob-white: #ffffff;
        }

        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
            font-family: 'Plus Jakarta Sans', sans-serif;
        }

        body {
            background:
                radial-gradient(circle at 8% -10%, rgba(18, 73, 143, 0.16), transparent 40%),
                radial-gradient(circle at 92% 0%, rgba(239, 51, 64, 0.12), transparent 36%),
                var(--ob-bg);
            color: var(--ob-text);
        }

        .ob-top-strip {
            background: linear-gradient(90deg, var(--ob-blue-900), var(--ob-blue-700));
            color: #dbe9ff;
            font-size: 12px;
            text-align: center;
            padding: 8px 12px;
            letter-spacing: 0.2px;
        }

        .ob-page {
            width: min(1200px, 100%);
            margin: 18px auto 26px;
            padding: 0 14px;
        }

        .ob-header {
            background: var(--ob-white);
            border: 1px solid var(--ob-border);
            border-radius: 14px;
            box-shadow: 0 8px 24px rgba(10, 47, 99, 0.08);
            padding: 14px 18px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 14px;
            flex-wrap: wrap;
        }

        .ob-brand {
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .ob-logo-box {
            width: 30px;
            height: 30px;
            border-radius: 6px;
            background: linear-gradient(135deg, var(--ob-blue-900) 0 70%, var(--ob-red-600) 70%);
            position: relative;
            overflow: hidden;
        }

        .ob-logo-box::after {
            content: "";
            position: absolute;
            inset: 8px;
            border-radius: 3px;
            background: var(--ob-white);
            opacity: 0.9;
        }

        .ob-brand-title {
            font-size: 18px;
            font-weight: 800;
            letter-spacing: 0.2px;
            color: var(--ob-blue-900);
        }

        .ob-brand-title span {
            color: var(--ob-red-600);
        }

        .ob-nav {
            display: flex;
            align-items: center;
            gap: 8px;
            flex-wrap: wrap;
        }

        .ob-nav a {
            text-decoration: none;
            font-size: 13px;
            font-weight: 700;
            color: var(--ob-blue-900);
            border: 1px solid var(--ob-border);
            border-radius: 999px;
            padding: 7px 12px;
            background: #f7faff;
            transition: 0.2s ease;
        }

        .ob-nav a:hover {
            transform: translateY(-1px);
            border-color: #b6cbed;
            background: #edf4ff;
        }

        .ob-nav a.active {
            color: #fff;
            border-color: transparent;
            background: linear-gradient(120deg, var(--ob-blue-900), var(--ob-blue-700));
        }

        .ob-nav a.ob-admin {
            color: #fff;
            border-color: transparent;
            background: linear-gradient(120deg, var(--ob-red-600), var(--ob-red-500));
        }

        .ob-hero {
            margin-top: 14px;
            display: grid;
            grid-template-columns: 1.2fr 0.8fr;
            gap: 14px;
        }

        .ob-hero-main,
        .ob-hero-side {
            background: var(--ob-white);
            border: 1px solid var(--ob-border);
            border-radius: 16px;
            box-shadow: 0 10px 24px rgba(17, 43, 79, 0.08);
        }

        .ob-hero-main {
            padding: 28px;
            background:
                linear-gradient(140deg, rgba(10, 47, 99, 0.04), rgba(239, 51, 64, 0.05)),
                var(--ob-white);
        }

        .ob-kicker {
            display: inline-block;
            font-size: 11px;
            text-transform: uppercase;
            letter-spacing: 0.8px;
            color: var(--ob-red-600);
            background: #ffeef0;
            border: 1px solid #ffd4d8;
            border-radius: 999px;
            padding: 5px 10px;
            margin-bottom: 10px;
            font-weight: 700;
        }

        .ob-hero-main h1 {
            font-size: clamp(28px, 4.5vw, 40px);
            line-height: 1.1;
            color: var(--ob-blue-900);
            margin-bottom: 10px;
        }

        .ob-hero-main p {
            color: var(--ob-muted);
            font-size: 14px;
            max-width: 580px;
            line-height: 1.6;
        }

        .ob-cta-row {
            margin-top: 18px;
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
        }

        .ob-btn {
            text-decoration: none;
            border-radius: 10px;
            padding: 10px 14px;
            font-size: 13px;
            font-weight: 700;
            transition: 0.2s ease;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            min-width: 160px;
        }

        .ob-btn-primary {
            color: #fff;
            background: linear-gradient(120deg, var(--ob-blue-900), var(--ob-blue-700));
        }

        .ob-btn-danger {
            color: #fff;
            background: linear-gradient(120deg, var(--ob-red-600), var(--ob-red-500));
        }

        .ob-btn:hover {
            transform: translateY(-1px);
            filter: brightness(1.04);
        }

        .ob-hero-side {
            padding: 16px;
            display: grid;
            gap: 10px;
            align-content: start;
        }

        .ob-status {
            border: 1px solid #cae0ff;
            background: #f2f8ff;
            border-radius: 12px;
            padding: 11px;
        }

        .ob-status small {
            display: block;
            font-size: 10px;
            text-transform: uppercase;
            letter-spacing: 0.8px;
            color: #4a6d9e;
            margin-bottom: 3px;
            font-weight: 700;
        }

        .ob-status strong {
            font-size: 15px;
            color: var(--ob-blue-900);
        }

        .ob-services {
            margin-top: 14px;
            display: grid;
            grid-template-columns: repeat(4, minmax(0, 1fr));
            gap: 10px;
        }

        .ob-service {
            text-decoration: none;
            background: var(--ob-white);
            border: 1px solid var(--ob-border);
            border-radius: 12px;
            padding: 14px;
            color: inherit;
            transition: 0.2s ease;
        }

        .ob-service:hover {
            transform: translateY(-2px);
            box-shadow: 0 10px 20px rgba(10, 47, 99, 0.08);
            border-color: #bcd1ee;
        }

        .ob-service .ob-icon {
            width: 34px;
            height: 34px;
            border-radius: 9px;
            background: #edf4ff;
            color: var(--ob-blue-900);
            display: inline-flex;
            align-items: center;
            justify-content: center;
            font-size: 16px;
            font-weight: 800;
            margin-bottom: 8px;
        }

        .ob-service strong {
            display: block;
            font-size: 14px;
            margin-bottom: 3px;
            color: var(--ob-blue-900);
        }

        .ob-service span {
            font-size: 12px;
            color: var(--ob-muted);
            line-height: 1.45;
        }

        .ob-products {
            margin-top: 14px;
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 10px;
        }

        .ob-product {
            background: var(--ob-white);
            border: 1px solid var(--ob-border);
            border-radius: 12px;
            padding: 14px;
        }

        .ob-product h3 {
            font-size: 16px;
            color: var(--ob-blue-900);
            margin-bottom: 5px;
        }

        .ob-product p {
            font-size: 13px;
            color: var(--ob-muted);
            line-height: 1.5;
            margin-bottom: 9px;
        }

        .ob-product a {
            text-decoration: none;
            font-size: 12px;
            font-weight: 700;
            color: var(--ob-red-600);
        }

        .ob-footer {
            margin-top: 14px;
            text-align: center;
            font-size: 12px;
            color: var(--ob-muted);
            background: #eef3fb;
            border: 1px solid #d9e4f4;
            border-radius: 12px;
            padding: 10px;
        }

        @media (max-width: 980px) {
            .ob-hero {
                grid-template-columns: 1fr;
            }

            .ob-services {
                grid-template-columns: 1fr 1fr;
            }

            .ob-products {
                grid-template-columns: 1fr;
            }
        }

        @media (max-width: 620px) {
            .ob-page {
                margin-top: 10px;
                padding: 0 10px;
            }

            .ob-header {
                padding: 12px;
            }

            .ob-hero-main {
                padding: 18px;
            }

            .ob-services {
                grid-template-columns: 1fr;
            }

            .ob-cta-row {
                flex-direction: column;
            }

            .ob-btn {
                width: 100%;
            }
        }
    </style>
</head>
<body>
<div class="ob-top-strip">Online Bank Secure Portal | Protected Sessions | Customer Support 24x7</div>

<div class="ob-page">
    <header class="ob-header">
        <div class="ob-brand">
            <span class="ob-logo-box"></span>
            <div class="ob-brand-title">Online <span>Bank</span></div>
        </div>
        <nav class="ob-nav">
            <a class="active" href="<%= cp %>/">Home</a>
            <a href="<%= cp %>/login">Login</a>
            <a href="<%= cp %>/register">Register</a>
            <a class="ob-admin" href="<%= cp %>/admin/loans">Admin Desk</a>
        </nav>
    </header>

    <section class="ob-hero">
        <article class="ob-hero-main">
            <span class="ob-kicker">Personal Banking</span>
            <h1>Banking That Feels Secure, Fast, and Simple</h1>
            <p>Access your student banking portal with a professional experience. Login, create accounts, submit loan requests, and manage services from one clean dashboard.</p>
            <div class="ob-cta-row">
                <a class="ob-btn ob-btn-primary" href="<%= cp %>/login">Customer Login</a>
                <a class="ob-btn ob-btn-danger" href="<%= cp %>/register">Open New Account</a>
            </div>
        </article>

        <aside class="ob-hero-side">
            <div class="ob-status">
                <small>Portal Status</small>
                <strong>System Online</strong>
            </div>
            <div class="ob-status">
                <small>Security</small>
                <strong>256-bit Encryption Active</strong>
            </div>
            <div class="ob-status">
                <small>Support</small>
                <strong>Ready for Customer Requests</strong>
            </div>
        </aside>
    </section>

    <section class="ob-services">
        <a class="ob-service" href="<%= cp %>/login">
            <span class="ob-icon">A</span>
            <strong>Accounts</strong>
            <span>Open dashboard and check account details instantly.</span>
        </a>
        <a class="ob-service" href="<%= cp %>/loan-request">
            <span class="ob-icon">L</span>
            <strong>Loans</strong>
            <span>Submit and track loan requests with clear status updates.</span>
        </a>
        <a class="ob-service" href="<%= cp %>/change-password">
            <span class="ob-icon">S</span>
            <strong>Security</strong>
            <span>Update password and keep your profile protected.</span>
        </a>
        <a class="ob-service" href="<%= cp %>/admin/loans">
            <span class="ob-icon">M</span>
            <strong>Management</strong>
            <span>Admin desk for reviewing loan applications quickly.</span>
        </a>
    </section>

    <section class="ob-products">
        <article class="ob-product">
            <h3>Student Account</h3>
            <p>Zero-balance focused account flow for students with smart onboarding.</p>
            <a href="<%= cp %>/register">Apply Now</a>
        </article>
        <article class="ob-product">
            <h3>Education Loan</h3>
            <p>Simple request workflow for education-focused lending support.</p>
            <a href="<%= cp %>/loan-request">Check Eligibility</a>
        </article>
        <article class="ob-product">
            <h3>Secure Banking</h3>
            <p>OTP and password protection model designed for safer access.</p>
            <a href="<%= cp %>/forgot-password">Recover Access</a>
        </article>
    </section>

    <footer class="ob-footer">
        Online Bank | Same trusted services, refreshed modern experience.
    </footer>
</div>
</body>
</html>
