<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.itsinbox.starter.util.LocaleUtil"%>
<%
    String errorMessage = (String) request.getAttribute("errorMessage");
    String ctx = request.getContextPath();
    String lang = LocaleUtil.getLanguageTag(request);
%>
<!DOCTYPE html>
<html lang="<%= lang %>" data-role="user">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title><%= LocaleUtil.message(request, "user.login.meta.title") %></title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="<%= ctx%>/assets/css/app.css">
    </head>
    <body class="grain">

        <div class="login-page">
            <div class="login-form-side">
                <div class="login-shell">
                    <div class="language-switcher language-switcher-corner">
                        <a class="language-switcher-link <%= "sr".equals(lang) ? "is-active" : "" %>" href="<%= ctx %>/login.jsp?lang=sr"><img src="<%= ctx %>/assets/flags/sr.svg" alt="Srpski">SR</a>
                        <a class="language-switcher-link <%= "en".equals(lang) ? "is-active" : "" %>" href="<%= ctx %>/login.jsp?lang=en"><img src="<%= ctx %>/assets/flags/gb.svg" alt="English">EN</a>
                    </div>
                    <div class="login-logo">
                        <svg width="28" height="28"><use href="<%= ctx%>/assets/icons.svg#logo"></use></svg>
                        <div class="login-logo-text">
                            <span class="login-logo-name">starter core</span>
                            <span class="login-logo-sub mono"><%= LocaleUtil.message(request, "user.login.logo.sub") %></span>
                        </div>
                    </div>

                    <h1 class="login-heading"><%= LocaleUtil.message(request, "user.login.heading") %></h1>
                    <p class="login-sub"><%= LocaleUtil.message(request, "user.login.subheading") %></p>

                    <form method="post" action="<%= ctx%>/login?lang=<%= lang %>" class="login-form">

                        <% if (errorMessage != null) {%>
                        <div class="alert-error"><%= errorMessage%></div>
                        <% }%>

                        <div class="field-group">
                            <div class="field-header">
                                <label class="field-label" for="identifier"><%= LocaleUtil.message(request, "user.login.identifier.label") %></label>
                            </div>
                            <input class="field-input" id="identifier" name="identifier" type="text"
                                   placeholder="<%= LocaleUtil.message(request, "user.login.identifier.placeholder") %>" autocomplete="username" required>
                        </div>

                        <div class="field-group">
                            <div class="field-header">
                                <label class="field-label" for="password"><%= LocaleUtil.message(request, "user.login.password.label") %></label>
                            </div>
                            <input class="field-input" id="password" name="password" type="password"
                                   placeholder="<%= LocaleUtil.message(request, "user.login.password.placeholder") %>" autocomplete="current-password" required>
                        </div>

                        <button type="submit" class="btn-primary">
                            <%= LocaleUtil.message(request, "user.login.submit") %>
                            <svg width="14" height="14"><use href="<%= ctx%>/assets/icons.svg#arrow-right"></use></svg>
                        </button>

                    </form>

                </div>

                <footer class="login-footer">
                    <span class="mono">v0.1.0</span>
                    <span>·</span>
                    <a href="<%= ctx%>/index.jsp?lang=<%= lang %>"><%= LocaleUtil.message(request, "common.home") %></a>
                </footer>
            </div>

            <!-- Right: decorative panel -->
            <div class="login-side-panel">
                <div class="deco-wrap">
                    <div class="deco-grid"></div>

                    <div class="deco-card">
                        <div class="deco-card-header">
                            <div class="deco-dot"></div>
                            <span class="deco-status mono"><%= LocaleUtil.message(request, "user.login.deco.status") %></span>
                        </div>
                        <p class="deco-desc"><%= LocaleUtil.message(request, "user.login.deco.description") %></p>
                        <div class="deco-stats">
                            <div>
                                <div class="deco-stat-label mono"><%= LocaleUtil.message(request, "user.login.deco.stat.sessions.label") %></div>
                                <div class="deco-stat-value">24h</div>
                                <div class="deco-stat-sub"><%= LocaleUtil.message(request, "user.login.deco.stat.sessions.value") %></div>
                            </div>
                            <div>
                                <div class="deco-stat-label mono"><%= LocaleUtil.message(request, "user.login.deco.stat.encryption.label") %></div>
                                <div class="deco-stat-value">AES-256</div>
                                <div class="deco-stat-sub"><%= LocaleUtil.message(request, "user.login.deco.stat.encryption.value") %></div>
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
