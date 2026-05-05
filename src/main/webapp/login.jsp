<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    String errorMessage = (String) request.getAttribute("errorMessage");
    boolean registrationEnabled = Boolean.TRUE.equals(request.getAttribute("registrationEnabled"));
    boolean justRegistered = "1".equals(request.getParameter("registered"));
    boolean verifyEmailSent = justRegistered && "1".equals(request.getParameter("verify"));
    boolean justVerified = "1".equals(request.getParameter("verified"));
    boolean verifyError = "1".equals(request.getParameter("verify_error"));
%>
<!DOCTYPE html>
<html lang="${lang}">
    <head>
        <script>(function(){var t=localStorage.getItem('starter-theme');if(t)document.documentElement.setAttribute('data-theme',t);})();</script>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${i18n['user.login.meta.title']}</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/assets/favicon.svg">
        <script src="${pageContext.request.contextPath}/assets/js/theme.js" defer></script>
    </head>
    <body class="grain">

        <div class="login-page">
            <div class="login-form-side">
                <div class="login-shell">
                    <div class="language-switcher language-switcher-corner">
                        <a class="language-switcher-link ${'sr' eq lang ? 'is-active' : ''}" href="${pageContext.request.contextPath}/login.jsp?lang=sr"><img src="${pageContext.request.contextPath}/assets/flags/sr.svg" alt="Srpski">SR</a>
                        <a class="language-switcher-link ${'en' eq lang ? 'is-active' : ''}" href="${pageContext.request.contextPath}/login.jsp?lang=en"><img src="${pageContext.request.contextPath}/assets/flags/gb.svg" alt="English">EN</a>
                    </div>
                    <div class="login-logo">
                        <svg width="28" height="28"><use href="${pageContext.request.contextPath}/assets/icons.svg#logo"></use></svg>
                        <div class="login-logo-text">
                            <span class="login-logo-name">starter core</span>
                            <span class="login-logo-sub mono">${i18n['user.login.logo.sub']}</span>
                        </div>
                    </div>

                    <h1 class="login-heading">${i18n['user.login.heading']}</h1>
                    <p class="login-sub">${i18n['user.login.subheading']}</p>

                    <form method="post" action="${pageContext.request.contextPath}/login?lang=${lang}" class="login-form">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                        <% if (verifyEmailSent) { %>
                        <div class="alert-success">${i18n['register.success.verify']}</div>
                        <% } else if (justRegistered) { %>
                        <div class="alert-success">${i18n['register.success']}</div>
                        <% } else if (justVerified) { %>
                        <div class="alert-success">${i18n['login.verified']}</div>
                        <% } else if (verifyError) { %>
                        <div class="alert-error">${i18n['login.verify_error']}</div>
                        <% } %>
                        <% if (errorMessage != null) {%>
                        <div class="alert-error"><%= errorMessage%></div>
                        <% }%>

                        <div class="field-group">
                            <div class="field-header">
                                <label class="field-label" for="identifier">${i18n['user.login.identifier.label']}</label>
                            </div>
                            <input class="field-input" id="identifier" name="identifier" type="text"
                                   placeholder="${i18n['user.login.identifier.placeholder']}" autocomplete="username" required>
                        </div>

                        <div class="field-group">
                            <div class="field-header">
                                <label class="field-label" for="password">${i18n['user.login.password.label']}</label>
                            </div>
                            <input class="field-input" id="password" name="password" type="password"
                                   placeholder="${i18n['user.login.password.placeholder']}" autocomplete="current-password" required>
                        </div>

                        <button type="submit" class="btn-primary">
                            ${i18n['user.login.submit']}
                            <svg width="14" height="14"><use href="${pageContext.request.contextPath}/assets/icons.svg#arrow-right"></use></svg>
                        </button>

                    </form>

                    <% if (registrationEnabled) { %>
                    <p class="login-sub" style="margin-top:16px;font-size:13px;">
                        ${i18n['login.register.prompt']}
                        <a href="${pageContext.request.contextPath}/register?lang=${lang}">${i18n['login.register.link']}</a>
                    </p>
                    <% } %>

                </div>

                <footer class="login-footer">
                    <span class="mono">v0.1.1</span>
                    <span>·</span>
                    <a href="${pageContext.request.contextPath}/index.jsp?lang=${lang}">${i18n['common.home']}</a>
                </footer>
            </div>

            <!-- Right: decorative panel -->
            <div class="login-side-panel">
                <div class="deco-wrap">
                    <div class="deco-grid"></div>

                    <div class="deco-card">
                        <div class="deco-card-header">
                            <div class="deco-dot"></div>
                            <span class="deco-status mono">${i18n['user.login.deco.status']}</span>
                        </div>
                        <p class="deco-desc">${i18n['user.login.deco.description']}</p>
                        <div class="deco-stats">
                            <div>
                                <div class="deco-stat-label mono">${i18n['user.login.deco.stat.sessions.label']}</div>
                                <div class="deco-stat-value">24h</div>
                                <div class="deco-stat-sub">${i18n['user.login.deco.stat.sessions.value']}</div>
                            </div>
                            <div>
                                <div class="deco-stat-label mono">${i18n['user.login.deco.stat.encryption.label']}</div>
                                <div class="deco-stat-value">AES-256</div>
                                <div class="deco-stat-sub">${i18n['user.login.deco.stat.encryption.value']}</div>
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
