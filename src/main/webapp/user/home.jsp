<%@page import="com.starter.user.avatar.UserAvatarDao"%>
<%@page import="com.starter.user.User"%>
<%@page import="com.starter.util.LocaleUtil"%>
<%@page import="com.starter.util.SessionKeys"%>
<%@page import="java.util.Locale"%>
<%@page import="java.util.Map"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    User currentUser = (User) session.getAttribute(SessionKeys.CURRENT_USER);
    String ctx = request.getContextPath();
    String lang = (String) request.getAttribute("lang");
    @SuppressWarnings(
    
    "unchecked")
    Map<String, String> supportedLanguages = (Map<String, String>) request.getAttribute("supportedLanguages");
    String initials = "";
    if (currentUser != null && currentUser.getFullName() != null) {
        String[] parts = currentUser.getFullName().trim().split("\\s+");
        if (parts.length >= 2) {
            initials = String.valueOf(parts[0].charAt(0)) + parts[1].charAt(0);
        } else if (parts.length == 1 && parts[0].length() > 0) {
            initials = String.valueOf(parts[0].charAt(0));
        }
    }
    initials = initials.toUpperCase();
    boolean hasAvatar = false;
    try {
        hasAvatar = currentUser != null && new UserAvatarDao().findByUserId(currentUser.getId()) != null;
    } catch (Exception ignored) {
    }
    String fullName = currentUser != null ? currentUser.getFullName() : LocaleUtil.message(request, "common.user.fallback");
    String roleLabel = currentUser != null && currentUser.getRole() != null
            ? LocaleUtil.message(request, "role." + currentUser.getRole().name().toLowerCase(Locale.ROOT))
            : "";
%>
<!DOCTYPE html>
<html lang="${lang}" data-role="user">
    <head>
        <script>(function(){var t=localStorage.getItem('starter-theme');if(t)document.documentElement.setAttribute('data-theme',t);})();</script>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${i18n['user.home.meta.title']}</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="<%= ctx%>/assets/css/app.css">
        <link rel="icon" type="image/svg+xml" href="<%= ctx%>/assets/favicon.svg">
        <script src="<%= ctx%>/assets/js/theme.js" defer></script>
    </head>
    <body>

        <div class="app-shell">

            <!-- Sidebar -->
            <aside class="sidebar">
                <div class="sidebar-header">
                    <svg width="24" height="24"><use href="<%= ctx%>/assets/icons.svg#logo"></use></svg>
                    <div class="sidebar-header-text">
                        <span class="sidebar-name">starter core</span>
                        <span class="sidebar-role-label mono">${i18n['common.role.user_short']}</span>
                    </div>
                </div>

                <nav class="sidebar-nav">
                    <div class="nav-section mono">${i18n['common.menu']}</div>

                    <a href="<%= ctx%>/user/home.jsp?lang=${lang}" class="nav-item nav-item--active">
                        <svg width="16" height="16"><use href="<%= ctx%>/assets/icons.svg#home"></use></svg>
                        ${i18n['common.home']}
                    </a>

                    <a href="<%= ctx%>/user/profile.jsp?lang=${lang}" class="nav-item">
                        <svg width="16" height="16"><use href="<%= ctx%>/assets/icons.svg#user"></use></svg>
                        ${i18n['common.profile']}
                    </a>

                    <a href="#" class="nav-item">
                        <svg width="16" height="16"><use href="<%= ctx%>/assets/icons.svg#settings"></use></svg>
                        ${i18n['common.settings']}
                    </a>
                </nav>

                <div class="sidebar-footer">
                    <button class="theme-toggle" onclick="toggleTheme()" type="button">
                        <svg width="14" height="14" class="theme-toggle-icon-sun"><use href="<%= ctx%>/assets/icons.svg#sun"></use></svg>
                        <svg width="14" height="14" class="theme-toggle-icon-moon" style="display:none"><use href="<%= ctx%>/assets/icons.svg#moon"></use></svg>
                    </button>
                    <div class="user-chip">
                        <% if (hasAvatar) {%>
                        <img src="<%= ctx%>/avatar/<%= currentUser.getId()%>" class="avatar-img-sm" alt="<%= initials%>">
                        <% } else {%>
                        <div class="avatar mono"><%= initials%></div>
                        <% }%>
                        <div class="user-chip-info">
                            <div class="user-chip-name"><%= currentUser != null ? currentUser.getFullName() : ""%></div>
                            <div class="user-chip-email"><%= currentUser != null ? currentUser.getEmail() : ""%></div>
                        </div>
                        <a href="<%= ctx%>/logout?lang=${lang}" class="logout-btn" title="${i18n['common.logout']}">
                            <svg width="14" height="14"><use href="<%= ctx%>/assets/icons.svg#logout"></use></svg>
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
                            <% for (Map.Entry<String, String> entry : supportedLanguages.entrySet()) {%>
                            <a class="language-switcher-link <%= entry.getKey().equals(lang) ? "is-active" : ""%>" href="<%= ctx%>/user/home.jsp?lang=<%= entry.getKey()%>"><img src="<%= ctx%>/assets/flags/<%= "sr".equals(entry.getKey()) ? "sr.svg" : "gb.svg"%>" alt="<%= entry.getValue()%>"><%= entry.getKey().toUpperCase(Locale.ROOT)%></a>
                                <% }%>
                        </div>
                    </div>
                </header>

                <div class="page-content">
                    <div class="gap-grid">

                        <!-- Welcome card -->
                        <div class="panel">
                            <div class="panel-body-lg">
                                <div class="welcome-eyebrow mono">${i18n['user.home.welcome.eyebrow']}</div>
                                <div class="welcome-title"><%= LocaleUtil.format(request, "user.home.welcome.title", fullName)%></div>
                                <div class="welcome-desc">${i18n['user.home.welcome.description']}</div>

                                <div class="quick-grid">
                                    <div class="quick-action quick-action--done">
                                        <div class="quick-action-top">
                                            <span class="quick-step mono">01</span>
                                            <svg width="14" height="14" class="text-accent"><use href="<%= ctx%>/assets/icons.svg#check"></use></svg>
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
                                        <div class="info-item-value"><%= currentUser != null ? currentUser.getFullName() : ""%></div>
                                    </div>
                                    <div>
                                        <div class="info-item-label mono">${i18n['common.email']}</div>
                                        <div class="info-item-value"><%= currentUser != null ? currentUser.getEmail() : ""%></div>
                                    </div>
                                    <div>
                                        <div class="info-item-label mono">${i18n['common.role']}</div>
                                        <div class="info-item-value"><%= roleLabel%></div>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Empty state -->
                        <div class="panel">
                            <div class="empty-state">
                                <div class="empty-icon">
                                    <svg width="20" height="20"><use href="<%= ctx%>/assets/icons.svg#table"></use></svg>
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
