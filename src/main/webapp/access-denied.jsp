<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%  String ctx = request.getContextPath();%>
<!DOCTYPE html>
<html lang="sr">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Access Denied — Starter Core</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="<%= ctx%>/assets/css/app.css">
    </head>
    <body>

        <div class="error-page">
            <div class="error-card">
                <div class="error-code mono">403</div>
                <h1 class="error-title">Pristup odbijen</h1>
                <p class="error-desc">Nemaš dozvolu za pristup ovoj stranici.</p>
                <a class="landing-btn-ghost" href="<%= ctx%>/index.jsp">
                    <svg width="14" height="14"><use href="<%= ctx%>/assets/icons.svg#arrow-left"></use></svg>
                    Nazad na početnu
                </a>
            </div>
        </div>

    </body>
</html>
