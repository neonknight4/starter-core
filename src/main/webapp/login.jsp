<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    String errorMessage = (String) request.getAttribute("errorMessage");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="sr" data-role="user">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>User Login — Starter Core</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="<%= ctx%>/assets/css/app.css">
    </head>
    <body class="grain">

        <div class="login-page">
            <div class="login-form-side">
                <div class="login-shell">
                    <div class="login-logo">
                        <svg width="28" height="28"><use href="<%= ctx%>/assets/icons.svg#logo"></use></svg>
                        <div class="login-logo-text">
                            <span class="login-logo-name">starter core</span>
                            <span class="login-logo-sub mono">user portal</span>
                        </div>
                    </div>

                    <h1 class="login-heading">Dobrodošao nazad</h1>
                    <p class="login-sub">Uloguj se da nastaviš.</p>

                    <form method="post" action="<%= ctx%>/login" class="login-form">

                        <% if (errorMessage != null) {%>
                        <div class="alert-error"><%= errorMessage%></div>
                        <% }%>

                        <div class="field-group">
                            <div class="field-header">
                                <label class="field-label" for="identifier">Email adresa ili korisničko ime</label>
                            </div>
                            <input class="field-input" id="identifier" name="identifier" type="text"
                                   placeholder="email@example.com" autocomplete="username" required>
                        </div>

                        <div class="field-group">
                            <div class="field-header">
                                <label class="field-label" for="password">Lozinka</label>
                            </div>
                            <input class="field-input" id="password" name="password" type="password"
                                   placeholder="Unesi lozinku" autocomplete="current-password" required>
                        </div>

                        <button type="submit" class="btn-primary">
                            Prijavi se
                            <svg width="14" height="14"><use href="<%= ctx%>/assets/icons.svg#arrow-right"></use></svg>
                        </button>

                    </form>

                </div>

                <footer class="login-footer">
                    <span class="mono">v0.1.0</span>
                    <span>·</span>
                    <a href="<%= ctx%>/index.jsp">Početna</a>
                </footer>
            </div>

            <!-- Right: decorative panel -->
            <div class="login-side-panel">
                <div class="deco-wrap">
                    <div class="deco-grid"></div>

                    <div class="deco-card">
                        <div class="deco-card-header">
                            <div class="deco-dot"></div>
                            <span class="deco-status mono">portal · online</span>
                        </div>
                        <p class="deco-desc">
                            Tvoj radni prostor. Brz pristup svemu što ti treba iz jedne tačke.
                        </p>
                        <div class="deco-stats">
                            <div>
                                <div class="deco-stat-label mono">Sesije</div>
                                <div class="deco-stat-value">24h</div>
                                <div class="deco-stat-sub">Rolling auth</div>
                            </div>
                            <div>
                                <div class="deco-stat-label mono">Enkripcija</div>
                                <div class="deco-stat-value">AES-256</div>
                                <div class="deco-stat-sub">U tranzitu</div>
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
