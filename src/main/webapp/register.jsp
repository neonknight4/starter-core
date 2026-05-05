<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    boolean isEnabled = Boolean.TRUE.equals(request.getAttribute("registrationEnabled"));
    String errorMessage = (String) request.getAttribute("errorMessage");
    String ctx = request.getContextPath();
    String lang = (String) request.getAttribute("lang");
    if (lang == null) lang = "sr";
%>
<!DOCTYPE html>
<html lang="${lang}">
    <head>
        <script>(function(){var t=localStorage.getItem('starter-theme');if(t)document.documentElement.setAttribute('data-theme',t);})();</script>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${i18n['register.meta.title']}</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="<%= ctx%>/assets/css/app.css">
        <link rel="icon" type="image/svg+xml" href="<%= ctx%>/assets/favicon.svg">
        <script src="<%= ctx%>/assets/js/theme.js" defer></script>
    </head>
    <body class="grain">

        <% if (isEnabled) { %>

        <div class="login-page">
            <div class="login-form-side">
                <div class="login-shell">
                    <div class="language-switcher language-switcher-corner">
                        <a class="language-switcher-link ${'sr' eq lang ? 'is-active' : ''}" href="<%= ctx%>/register?lang=sr"><img src="<%= ctx%>/assets/flags/sr.svg" alt="Srpski">SR</a>
                        <a class="language-switcher-link ${'en' eq lang ? 'is-active' : ''}" href="<%= ctx%>/register?lang=en"><img src="<%= ctx%>/assets/flags/gb.svg" alt="English">EN</a>
                    </div>
                    <div class="login-logo">
                        <svg width="28" height="28"><use href="<%= ctx%>/assets/icons.svg#logo"></use></svg>
                        <div class="login-logo-text">
                            <span class="login-logo-name">starter core</span>
                            <span class="login-logo-sub mono">${i18n['user.login.logo.sub']}</span>
                        </div>
                    </div>

                    <h1 class="login-heading">${i18n['register.heading']}</h1>
                    <p class="login-sub">${i18n['register.subheading']}</p>

                    <form method="post" action="<%= ctx%>/register?lang=<%= lang%>" class="login-form">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                        <% if (errorMessage != null) { %>
                        <div class="alert-error"><%= errorMessage%></div>
                        <% } %>

                        <div class="field-group">
                            <div class="field-header">
                                <label class="field-label" for="fullName">${i18n['register.fullname.label']}</label>
                            </div>
                            <input class="field-input" id="fullName" name="fullName" type="text"
                                   placeholder="${i18n['register.fullname.placeholder']}" autocomplete="name" required>
                        </div>

                        <div class="field-group">
                            <div class="field-header">
                                <label class="field-label" for="email">${i18n['register.email.label']}</label>
                            </div>
                            <input class="field-input" id="email" name="email" type="email"
                                   placeholder="${i18n['register.email.placeholder']}" autocomplete="email" required>
                        </div>

                        <div class="field-group">
                            <div class="field-header">
                                <label class="field-label" for="password">${i18n['register.password.label']}</label>
                            </div>
                            <input class="field-input" id="password" name="password" type="password"
                                   placeholder="${i18n['register.password.placeholder']}" autocomplete="new-password" required>
                        </div>

                        <div class="field-group">
                            <div class="field-header">
                                <label class="field-label" for="confirmPassword">${i18n['register.confirm.label']}</label>
                            </div>
                            <input class="field-input" id="confirmPassword" name="confirmPassword" type="password"
                                   placeholder="${i18n['register.confirm.placeholder']}" autocomplete="new-password" required>
                        </div>

                        <button type="submit" class="btn-primary">
                            ${i18n['register.submit']}
                            <svg width="14" height="14"><use href="<%= ctx%>/assets/icons.svg#arrow-right"></use></svg>
                        </button>

                    </form>

                    <p class="login-sub" style="margin-top:16px;font-size:13px;">
                        <a href="<%= ctx%>/login.jsp?lang=<%= lang%>">${i18n['register.login.link']}</a>
                    </p>
                </div>

                <footer class="login-footer">
                    <span class="mono">v0.1.1</span>
                    <span>·</span>
                    <a href="<%= ctx%>/index.jsp?lang=<%= lang%>">${i18n['common.home']}</a>
                </footer>
            </div>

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

        <% } else { %>

        <div class="error-page">
            <div class="error-card">
                <div class="error-icon-box">
                    <svg width="24" height="24"><use href="<%= ctx%>/assets/icons.svg#lock"></use></svg>
                </div>
                <div class="mono error-label">${i18n['register.disabled.title']}</div>
                <h1 class="error-title">${i18n['register.disabled.desc']}</h1>
                <div class="error-actions">
                    <a class="landing-btn-ghost" href="<%= ctx%>/login.jsp?lang=<%= lang%>">
                        ← ${i18n['register.login.link']}
                    </a>
                </div>
            </div>
        </div>

        <% } %>

    </body>
</html>
