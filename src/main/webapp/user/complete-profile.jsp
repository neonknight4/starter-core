<%@page import="com.itsinbox.starter.model.User"%>
<%@page import="com.itsinbox.starter.util.SessionKeys"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    User currentUser = (User) session.getAttribute(SessionKeys.CURRENT_USER);
    String errorMessage = (String) request.getAttribute("errorMessage");
    String ctx = request.getContextPath();
    String displayName = currentUser != null ? currentUser.getFullName() : "korisniče";
%>
<!DOCTYPE html>
<html lang="sr" data-role="user">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Podesi lozinku — Starter Core</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/app.css">
</head>
<body class="grain">

<div class="login-page">
    <div class="login-form-side">
        <div class="login-shell">
            <div class="login-logo">
                <svg width="28" height="28"><use href="<%= ctx %>/assets/icons.svg#logo"></use></svg>
                <div class="login-logo-text">
                    <span class="login-logo-name">starter core</span>
                    <span class="login-logo-sub mono">first login</span>
                </div>
            </div>

            <h1 class="login-heading">Podesi lozinku</h1>
            <p class="login-sub">Zdravo, <%= displayName %>. Pre nego što nastaviš, postavi novu lozinku za tvoj nalog.</p>

            <form method="post" action="<%= ctx %>/complete-profile" class="login-form">

                <% if (errorMessage != null) { %>
                <div class="alert-error"><%= errorMessage %></div>
                <% } %>

                <div class="field-group">
                    <div class="field-header">
                        <label class="field-label" for="newPassword">Nova lozinka</label>
                    </div>
                    <input class="field-input" id="newPassword" name="newPassword" type="password"
                           placeholder="Najmanje 8 karaktera" autocomplete="new-password" required>
                </div>

                <div class="field-group">
                    <div class="field-header">
                        <label class="field-label" for="confirmPassword">Potvrdi lozinku</label>
                    </div>
                    <input class="field-input" id="confirmPassword" name="confirmPassword" type="password"
                           placeholder="Ponovi lozinku" autocomplete="new-password" required>
                </div>

                <button type="submit" class="btn-primary">
                    Sačuvaj lozinku i nastavi
                    <svg width="14" height="14"><use href="<%= ctx %>/assets/icons.svg#arrow-right"></use></svg>
                </button>

            </form>

        </div>

        <footer class="login-footer">
            <span class="mono">v0.1.0</span>
            <span>·</span>
            <a href="<%= ctx %>/logout">Odjava</a>
        </footer>
    </div>

    <div class="login-side-panel">
        <div class="deco-wrap">
            <div class="deco-grid"></div>

            <div class="deco-card">
                <div class="deco-card-header">
                    <div class="deco-dot"></div>
                    <span class="deco-status mono">onboarding · korak 1/1</span>
                </div>
                <p class="deco-desc">
                    Tvoja privremena lozinka je aktivna. Postavi novu pre prvog ulaska u sistem.
                </p>
                <div class="deco-stats">
                    <div>
                        <div class="deco-stat-label mono">Minimum</div>
                        <div class="deco-stat-value">8</div>
                        <div class="deco-stat-sub">Karaktera</div>
                    </div>
                    <div>
                        <div class="deco-stat-label mono">Korak</div>
                        <div class="deco-stat-value">1/1</div>
                        <div class="deco-stat-sub">Onboarding</div>
                    </div>
                </div>
            </div>

            <div class="deco-orb"></div>
            <div class="deco-orb-2"></div>
            <div class="deco-bottom mono">app.starter.core</div>
        </div>
    </div>

</div>

</body>
</html>
