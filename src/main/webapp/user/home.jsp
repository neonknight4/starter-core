<%@page import="com.starter.util.LocaleUtil"%>
<%@page import="java.util.Locale"%>
<%@page import="java.util.Map"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="${lang}" data-role="user" data-theme="${theme}" data-ctx="${pageContext.request.contextPath}">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${i18n['user.home.meta.title']}</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/assets/favicon.svg">
        <script src="${pageContext.request.contextPath}/assets/js/theme.js" defer></script>
    </head>
    <body>

        <div class="app-shell">

            <!-- Sidebar -->
            <aside class="sidebar">
                <div class="sidebar-header">
                    <svg width="24" height="24"><use href="${pageContext.request.contextPath}/assets/icons.svg#logo"></use></svg>
                    <div class="sidebar-header-text">
                        <span class="sidebar-name">starter core</span>
                        <span class="sidebar-role-label mono">${i18n['common.role.user_short']}</span>
                    </div>
                </div>

                <nav class="sidebar-nav">
                    <div class="nav-section mono">${i18n['common.menu']}</div>

                    <a href="${pageContext.request.contextPath}/user/home?lang=${lang}" class="nav-item nav-item--active">
                        <svg width="16" height="16"><use href="${pageContext.request.contextPath}/assets/icons.svg#home"></use></svg>
                        ${i18n['common.home']}
                    </a>

                    <a href="${pageContext.request.contextPath}/user/profile?lang=${lang}" class="nav-item">
                        <svg width="16" height="16"><use href="${pageContext.request.contextPath}/assets/icons.svg#user"></use></svg>
                        ${i18n['common.profile']}
                    </a>

                    <a href="#" class="nav-item">
                        <svg width="16" height="16"><use href="${pageContext.request.contextPath}/assets/icons.svg#settings"></use></svg>
                        ${i18n['common.settings']}
                    </a>
                </nav>

                <div class="sidebar-footer">
                    <button class="theme-toggle" onclick="toggleTheme()" type="button">
                        <svg width="14" height="14" class="theme-toggle-icon-sun"><use href="${pageContext.request.contextPath}/assets/icons.svg#sun"></use></svg>
                        <svg width="14" height="14" class="theme-toggle-icon-moon" style="display:none"><use href="${pageContext.request.contextPath}/assets/icons.svg#moon"></use></svg>
                    </button>
                    <div class="user-chip">
                        <% if (Boolean.TRUE.equals(request.getAttribute("hasAvatar"))) { %>
                        <img src="${pageContext.request.contextPath}/avatar/${requestScope.userId}" class="avatar-img-sm" alt="${requestScope.userInitials}">
                        <% } else { %>
                        <div class="avatar mono">${requestScope.userInitials}</div>
                        <% } %>
                        <div class="user-chip-info">
                            <div class="user-chip-name">${requestScope.userFullName}</div>
                            <div class="user-chip-email">${requestScope.userEmail}</div>
                        </div>
                        <a href="${pageContext.request.contextPath}/logout?lang=${lang}" class="logout-btn" title="${i18n['common.logout']}">
                            <svg width="14" height="14"><use href="${pageContext.request.contextPath}/assets/icons.svg#logout"></use></svg>
                        </a>
                    </div>
                </div>
            </aside>

            <!-- Main -->
            <main class="shell-main">

                <header class="page-header page-header--split">
                    <div>
                        <h1 class="page-title">${i18n['user.home.title']}</h1>
                        <p class="page-subtitle">${i18n['user.home.subtitle']}</p>
                    </div>
                    <div class="page-header-actions">
                        <div class="language-switcher">
                            <% for (Map.Entry<String, String> entry : ((Map<String, String>) request.getAttribute("supportedLanguages")).entrySet()) { %>
                            <a class="language-switcher-link <%= entry.getKey().equals((String) request.getAttribute("lang")) ? "is-active" : "" %>"
                               href="${pageContext.request.contextPath}/user/home?lang=<%= entry.getKey() %>">
                                <img src="${pageContext.request.contextPath}/assets/flags/<%= "sr".equals(entry.getKey()) ? "sr.svg" : "gb.svg" %>" alt="<%= entry.getValue() %>">
                                <%= entry.getKey().toUpperCase(Locale.ROOT) %>
                            </a>
                            <% } %>
                        </div>
                    </div>
                </header>

                <div class="page-content">
                    <div class="gap-grid">

                        <!-- Welcome card -->
                        <div class="panel">
                            <div class="panel-body-lg">
                                <div class="welcome-eyebrow mono">${i18n['user.home.welcome.eyebrow']}</div>
                                <div class="welcome-title">${requestScope.welcomeTitle}</div>
                                <div class="welcome-desc">${i18n['user.home.welcome.description']}</div>

                                <div class="quick-grid">
                                    <div class="quick-action quick-action--done">
                                        <div class="quick-action-top">
                                            <span class="quick-step mono">01</span>
                                            <svg width="14" height="14" class="text-accent"><use href="${pageContext.request.contextPath}/assets/icons.svg#check"></use></svg>
                                        </div>
                                        <div class="quick-title">${i18n['user.home.quick.account.title']}</div>
                                        <div class="quick-desc">${i18n['user.home.quick.account.description']}</div>
                                    </div>
                                    <div class="quick-action">
                                        <div class="quick-action-top">
                                            <span class="quick-step mono">02</span>
                                        </div>
                                        <div class="quick-title">${i18n['user.home.quick.profile.title']}</div>
                                        <div class="quick-desc">${i18n['user.home.quick.profile.description']}</div>
                                    </div>
                                    <div class="quick-action quick-action--locked">
                                        <div class="quick-action-top">
                                            <span class="quick-step mono">03</span>
                                        </div>
                                        <div class="quick-title">${i18n['user.home.quick.team.title']}</div>
                                        <div class="quick-desc">${i18n['user.home.quick.team.description']}</div>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- User info panel -->
                        <div class="panel">
                            <div class="panel-body">
                                <div class="welcome-eyebrow mono">${i18n['user.home.account.eyebrow']}</div>
                                <div class="info-grid">
                                    <div>
                                        <div class="info-item-label mono">${i18n['common.full_name']}</div>
                                        <div class="info-item-value">${requestScope.userFullName}</div>
                                    </div>
                                    <div>
                                        <div class="info-item-label mono">${i18n['common.email']}</div>
                                        <div class="info-item-value">${requestScope.userEmail}</div>
                                    </div>
                                    <div>
                                        <div class="info-item-label mono">${i18n['common.role']}</div>
                                        <div class="info-item-value">${requestScope.roleLabel}</div>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Empty state -->
                        <div class="panel">
                            <div class="empty-state">
                                <div class="empty-icon">
                                    <svg width="20" height="20"><use href="${pageContext.request.contextPath}/assets/icons.svg#table"></use></svg>
                                </div>
                                <div class="empty-title">${i18n['user.home.empty.title']}</div>
                                <div class="empty-desc">${i18n['user.home.empty.description']}</div>
                            </div>
                        </div>

                    </div>
                </div>
            </main>

        </div>

    </body>
</html>
