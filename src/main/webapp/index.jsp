<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%  String ctx = request.getContextPath();%>
<!DOCTYPE html>
<html lang="sr">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Starter Core</title>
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

                <div class="landing-logo">
                    <svg width="32" height="32"><use href="<%= ctx%>/assets/icons.svg#logo"></use></svg>
                    <span class="landing-logo-name">starter core</span>
                </div>

                <div class="landing-eyebrow mono">Maven · Jakarta EE · Java 17</div>

                <h1 class="landing-title">Starter template<br/>za Java web projekte</h1>

                <p class="landing-desc">
                    Maven starter projekat sa JSP, JSF i MySQL na TomEE 10.
                    Admin i regular user flow sa zasebnim login stranicama i dashboardima.
                </p>

                <div class="landing-actions">
                    <a class="landing-btn-primary" href="<%= ctx%>/admin/login.xhtml">
                        <svg width="14" height="14"><use href="<%= ctx%>/assets/icons.svg#shield"></use></svg>
                        Admin Login
                    </a>
                    <a class="landing-btn-ghost" href="<%= ctx%>/login.jsp">
                        <svg width="14" height="14"><use href="<%= ctx%>/assets/icons.svg#user"></use></svg>
                        User Login
                    </a>
                </div>

                <div class="landing-footer mono">v0.1.0 · starter-core</div>

            </div>
        </div>

    </body>
</html>
