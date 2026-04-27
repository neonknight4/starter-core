<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.itsinbox.starter.util.LocaleUtil"%>
<%
    String ctx = request.getContextPath();
    String lang = LocaleUtil.getLanguageTag(request);
%>
<!DOCTYPE html>
<html lang="<%= lang %>">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title><%= LocaleUtil.message(request, "landing.meta.title") %></title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="<%= ctx%>/assets/css/app.css">
    </head>
    <body class="grain">

        <div class="landing-page">
            <div class="landing-bg-orb-1"></div>
            <div class="landing-bg-orb-2"></div>

            <div class="landing-card">
                <div class="language-switcher language-switcher-corner">
                    <a class="language-switcher-link <%= "sr".equals(lang) ? "is-active" : "" %>" href="<%= ctx %>/index.jsp?lang=sr"><img src="<%= ctx %>/assets/flags/sr.svg" alt="Srpski">SR</a>
                    <a class="language-switcher-link <%= "en".equals(lang) ? "is-active" : "" %>" href="<%= ctx %>/index.jsp?lang=en"><img src="<%= ctx %>/assets/flags/gb.svg" alt="English">EN</a>
                </div>

                <div class="landing-logo">
                    <svg width="32" height="32"><use href="<%= ctx%>/assets/icons.svg#logo"></use></svg>
                    <span class="landing-logo-name">starter core</span>
                </div>

                <div class="landing-eyebrow mono"><%= LocaleUtil.message(request, "landing.eyebrow") %></div>

                <h1 class="landing-title"><%= LocaleUtil.message(request, "landing.title") %><br/><%= LocaleUtil.message(request, "landing.title.highlight") %></h1>

                <p class="landing-desc"><%= LocaleUtil.message(request, "landing.description") %></p>

                <div class="landing-actions">
                    <a class="landing-btn-primary" href="<%= ctx%>/admin/login.xhtml?lang=<%= lang %>">
                        <svg width="14" height="14"><use href="<%= ctx%>/assets/icons.svg#shield"></use></svg>
                        <%= LocaleUtil.message(request, "landing.action.admin") %>
                    </a>
                    <a class="landing-btn-ghost" href="<%= ctx%>/login.jsp?lang=<%= lang %>">
                        <svg width="14" height="14"><use href="<%= ctx%>/assets/icons.svg#user"></use></svg>
                        <%= LocaleUtil.message(request, "landing.action.user") %>
                    </a>
                </div>

                <div class="landing-footer mono"><%= LocaleUtil.message(request, "landing.footer") %></div>

            </div>
        </div>

    </body>
</html>
