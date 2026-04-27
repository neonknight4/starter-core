<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.Locale"%>
<%@page import="java.util.Map"%>
<%
    String ctx = request.getContextPath();
    String lang = (String) request.getAttribute("lang");
    @SuppressWarnings("unchecked")
    Map<String, String> supportedLanguages = (Map<String, String>) request.getAttribute("supportedLanguages");
%>
<!DOCTYPE html>
<html lang="${lang}">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${i18n['access.denied.meta.title']}</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="<%= ctx%>/assets/css/app.css">
        <link rel="icon" type="image/svg+xml" href="<%= ctx%>/assets/favicon.svg">
    </head>
    <body>

        <div class="error-page">
            <div class="error-card">
                <div class="language-switcher language-switcher-center">
                    <% for (Map.Entry<String, String> entry : supportedLanguages.entrySet()) {%>
                    <a class="language-switcher-link <%= entry.getKey().equals(lang) ? "is-active" : ""%>" href="<%= ctx%>/access-denied.jsp?lang=<%= entry.getKey()%>"><img src="<%= ctx%>/assets/flags/<%= "sr".equals(entry.getKey()) ? "sr.svg" : "gb.svg"%>" alt="<%= entry.getValue()%>"><%= entry.getKey().toUpperCase(Locale.ROOT)%></a>
                        <% }%>
                </div>
                <div class="error-code mono">403</div>
                <h1 class="error-title">${i18n['access.denied.title']}</h1>
                <p class="error-desc">${i18n['access.denied.description']}</p>
                <a class="landing-btn-ghost" href="${pageContext.request.contextPath}/index.jsp?lang=${lang}">
                    <svg width="14" height="14"><use href="<%= ctx%>/assets/icons.svg#arrow-left"></use></svg>
                    ${i18n['access.denied.back']}
                </a>
            </div>
        </div>

    </body>
</html>
