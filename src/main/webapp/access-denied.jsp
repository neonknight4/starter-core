<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.Locale"%>
<%
    String ctx = request.getContextPath();
    String lang = (String) request.getAttribute("lang");
    // reference code for display
    String refCode = Long.toHexString(System.currentTimeMillis()).substring(4, 12);
%>
<!DOCTYPE html>
<html lang="${lang}">
    <head>
        <script>(function(){var t=localStorage.getItem('starter-theme');if(t)document.documentElement.setAttribute('data-theme',t);})();</script>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${i18n['access.denied.meta.title']}</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="<%= ctx%>/assets/css/app.css">
        <link rel="icon" type="image/svg+xml" href="<%= ctx%>/assets/favicon.svg">
        <script src="<%= ctx%>/assets/js/theme.js" defer></script>
    </head>
    <body>

        <div class="error-page">
            <div class="error-bg-num" aria-hidden="true">403</div>
            <div class="error-card">

                <div class="error-icon-box">
                    <svg width="24" height="24"><use href="<%= ctx%>/assets/icons.svg#lock"></use></svg>
                </div>

                <div class="mono error-label error-label--danger">${i18n['access.denied.title']}</div>

                <h1 class="error-title">${i18n['access.denied.description']}</h1>

                <div class="error-actions">
                    <a class="landing-btn-ghost" href="<%= ctx%>/index.jsp?lang=<%= lang != null ? lang : "sr"%>">
                        ← ${i18n['access.denied.back']}
                    </a>
                </div>

                <div class="error-ref">ref · <%= refCode%></div>
            </div>
        </div>

    </body>
</html>
