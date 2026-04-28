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

        <div class="landing-app">

            <header class="landing-header">
                <div class="landing-header-logo">
                    <svg width="26" height="26"><use href="${pageContext.request.contextPath}/assets/icons.svg#logo"></use></svg>
                    <span class="landing-logo-name">starter core</span>
                </div>
                <div class="landing-header-actions">
                    <div class="language-switcher">
                        <a class="language-switcher-link ${'sr' eq lang ? 'is-active' : ''}" href="${pageContext.request.contextPath}/index.jsp?lang=sr"><img src="${pageContext.request.contextPath}/assets/flags/sr.svg" alt="Srpski">SR</a>
                        <a class="language-switcher-link ${'en' eq lang ? 'is-active' : ''}" href="${pageContext.request.contextPath}/index.jsp?lang=en"><img src="${pageContext.request.contextPath}/assets/flags/gb.svg" alt="English">EN</a>
                    </div>
                    <a class="landing-btn-ghost" href="${pageContext.request.contextPath}/login.jsp?lang=${lang}">
                        ${i18n['landing.action.user']}
                    </a>
                    <a class="landing-btn-primary" href="${pageContext.request.contextPath}/admin/login.xhtml?lang=${lang}">
                        ${i18n['landing.action.admin']}
                    </a>
                </div>
            </header>

            <main class="landing-hero">
                <div class="landing-hero-orb" aria-hidden="true"></div>
                <div class="landing-hero-content">
                    <div class="landing-eyebrow mono">${i18n['landing.eyebrow']}</div>
                    <h1 class="landing-title">${i18n['landing.title']}<br>${i18n['landing.title.highlight']}</h1>
                    <p class="landing-desc">${i18n['landing.description']}</p>
                    <div class="landing-actions">
                        <a class="landing-btn-primary landing-btn-primary--lg" href="${pageContext.request.contextPath}/login.jsp?lang=${lang}">
                            ${i18n['landing.action.user']}
                            <svg width="14" height="14"><use href="${pageContext.request.contextPath}/assets/icons.svg#arrow-right"></use></svg>
                        </a>
                        <a class="landing-btn-ghost" href="${pageContext.request.contextPath}/admin/login.xhtml?lang=${lang}">
                            ${i18n['landing.action.admin']}
                        </a>
                    </div>
                </div>
            </main>

            <footer class="landing-footer-bar">
                <span>${i18n['landing.footer']}</span>
                <span class="mono">© 2026 starter core</span>
            </footer>

        </div>

    </body>
</html>
