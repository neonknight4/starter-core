<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="${lang}">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${i18n['landing.meta.title']}</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/assets/favicon.svg">
    </head>
    <body class="grain">

        <div class="landing-page">
            <div class="landing-bg-orb-1"></div>
            <div class="landing-bg-orb-2"></div>

            <div class="landing-card">
                <div class="language-switcher language-switcher-corner">
                    <a class="language-switcher-link ${'sr' eq lang ? 'is-active' : ''}" href="${pageContext.request.contextPath}/index.jsp?lang=sr"><img src="${pageContext.request.contextPath}/assets/flags/sr.svg" alt="Srpski">SR</a>
                    <a class="language-switcher-link ${'en' eq lang ? 'is-active' : ''}" href="${pageContext.request.contextPath}/index.jsp?lang=en"><img src="${pageContext.request.contextPath}/assets/flags/gb.svg" alt="English">EN</a>
                </div>

                <div class="landing-logo">
                    <svg width="32" height="32"><use href="${pageContext.request.contextPath}/assets/icons.svg#logo"></use></svg>
                    <span class="landing-logo-name">starter core</span>
                </div>

                <div class="landing-eyebrow mono">${i18n['landing.eyebrow']}</div>

                <h1 class="landing-title">${i18n['landing.title']}<br/>${i18n['landing.title.highlight']}</h1>

                <p class="landing-desc">${i18n['landing.description']}</p>

                <div class="landing-actions">
                    <a class="landing-btn-primary" href="${pageContext.request.contextPath}/admin/login.xhtml?lang=${lang}">
                        <svg width="14" height="14"><use href="${pageContext.request.contextPath}/assets/icons.svg#shield"></use></svg>
                        ${i18n['landing.action.admin']}
                    </a>
                    <a class="landing-btn-ghost" href="${pageContext.request.contextPath}/login.jsp?lang=${lang}">
                        <svg width="14" height="14"><use href="${pageContext.request.contextPath}/assets/icons.svg#user"></use></svg>
                        ${i18n['landing.action.user']}
                    </a>
                </div>

                <div class="landing-footer mono">${i18n['landing.footer']}</div>

            </div>
        </div>

    </body>
</html>
