<%@page import="com.itsinbox.starter.model.User"%>
<%@page import="com.itsinbox.starter.util.LocaleUtil"%>
<%@page import="com.itsinbox.starter.util.SessionKeys"%>
<%@page import="java.util.Locale"%>
<%@page import="java.util.Map"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    User currentUser = (User) session.getAttribute(SessionKeys.CURRENT_USER);
    String errorMessage = (String) request.getAttribute("errorMessage");
    String ctx = request.getContextPath();
    String lang = LocaleUtil.getLanguageTag(request);
    Map<String, String> supportedLanguages = LocaleUtil.getSupportedLanguages(request);
    String displayName = currentUser != null ? currentUser.getFullName() : LocaleUtil.message(request, "common.user.fallback");
%>
<!DOCTYPE html>
<html lang="<%= lang %>" data-role="user">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%= LocaleUtil.message(request, "onboarding.meta.title") %></title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/app.css">
</head>
<body class="grain">

<div class="login-page">
    <div class="login-form-side">
        <div class="login-shell">
            <div class="language-switcher language-switcher-corner">
                <% for (Map.Entry<String, String> entry : supportedLanguages.entrySet()) { %>
                <a class="language-switcher-link <%= entry.getKey().equals(lang) ? "is-active" : "" %>" href="<%= ctx %>/user/complete-profile.jsp?lang=<%= entry.getKey() %>"><img src="<%= ctx %>/assets/flags/<%= "sr".equals(entry.getKey()) ? "sr.svg" : "gb.svg" %>" alt="<%= entry.getValue() %>"><%= entry.getKey().toUpperCase(Locale.ROOT) %></a>
                <% } %>
            </div>
            <div class="login-logo">
                <svg width="28" height="28"><use href="<%= ctx %>/assets/icons.svg#logo"></use></svg>
                <div class="login-logo-text">
                    <span class="login-logo-name">starter core</span>
                    <span class="login-logo-sub mono"><%= LocaleUtil.message(request, "onboarding.logo.sub") %></span>
                </div>
            </div>

            <h1 class="login-heading"><%= LocaleUtil.message(request, "onboarding.heading") %></h1>
            <p class="login-sub"><%= LocaleUtil.format(request, "onboarding.subheading", displayName) %></p>

            <form method="post" action="<%= ctx %>/complete-profile?lang=<%= lang %>" class="login-form">

                <% if (errorMessage != null) { %>
                <div class="alert-error"><%= errorMessage %></div>
                <% } %>

                <div class="field-group">
                    <div class="field-header">
                        <label class="field-label" for="newPassword"><%= LocaleUtil.message(request, "onboarding.new_password.label") %></label>
                    </div>
                    <input class="field-input" id="newPassword" name="newPassword" type="password"
                           placeholder="<%= LocaleUtil.message(request, "onboarding.new_password.placeholder") %>" autocomplete="new-password" required>
                </div>

                <div class="field-group">
                    <div class="field-header">
                        <label class="field-label" for="confirmPassword"><%= LocaleUtil.message(request, "onboarding.confirm_password.label") %></label>
                    </div>
                    <input class="field-input" id="confirmPassword" name="confirmPassword" type="password"
                           placeholder="<%= LocaleUtil.message(request, "onboarding.confirm_password.placeholder") %>" autocomplete="new-password" required>
                </div>

                <button type="submit" class="btn-primary">
                    <%= LocaleUtil.message(request, "onboarding.submit") %>
                    <svg width="14" height="14"><use href="<%= ctx %>/assets/icons.svg#arrow-right"></use></svg>
                </button>

            </form>

        </div>

        <footer class="login-footer">
            <span class="mono">v0.1.0</span>
            <span>·</span>
            <a href="<%= LocaleUtil.appendLanguage(ctx + "/logout", request) %>"><%= LocaleUtil.message(request, "common.logout") %></a>
        </footer>
    </div>

    <div class="login-side-panel">
        <div class="deco-wrap">
            <div class="deco-grid"></div>

            <div class="deco-card">
                <div class="deco-card-header">
                    <div class="deco-dot"></div>
                    <span class="deco-status mono"><%= LocaleUtil.message(request, "onboarding.deco.status") %></span>
                </div>
                <p class="deco-desc"><%= LocaleUtil.message(request, "onboarding.deco.description") %></p>
                <div class="deco-stats">
                    <div>
                        <div class="deco-stat-label mono"><%= LocaleUtil.message(request, "onboarding.deco.minimum.label") %></div>
                        <div class="deco-stat-value">8</div>
                        <div class="deco-stat-sub"><%= LocaleUtil.message(request, "onboarding.deco.minimum.value") %></div>
                    </div>
                    <div>
                        <div class="deco-stat-label mono"><%= LocaleUtil.message(request, "onboarding.deco.step.label") %></div>
                        <div class="deco-stat-value">1/1</div>
                        <div class="deco-stat-sub"><%= LocaleUtil.message(request, "onboarding.deco.step.value") %></div>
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
