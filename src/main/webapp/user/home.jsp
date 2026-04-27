<%@page import="com.itsinbox.starter.model.User"%>
<%@page import="com.itsinbox.starter.util.LocaleUtil"%>
<%@page import="com.itsinbox.starter.util.SessionKeys"%>
<%@page import="java.util.Locale"%>
<%@page import="java.util.Map"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    User currentUser = (User) session.getAttribute(SessionKeys.CURRENT_USER);
    String ctx = request.getContextPath();
    String lang = LocaleUtil.getLanguageTag(request);
    Map<String, String> supportedLanguages = LocaleUtil.getSupportedLanguages(request);
    String initials = "";
    if (currentUser != null && currentUser.getFullName() != null) {
        String[] parts = currentUser.getFullName().trim().split("\\s+");
        if (parts.length >= 2) initials = String.valueOf(parts[0].charAt(0)) + parts[1].charAt(0);
        else if (parts.length == 1 && parts[0].length() > 0) initials = String.valueOf(parts[0].charAt(0));
    }
    String fullName = currentUser != null ? currentUser.getFullName() : LocaleUtil.message(request, "common.user.fallback");
    String roleLabel = currentUser != null && currentUser.getRole() != null
            ? LocaleUtil.message(request, "role." + currentUser.getRole().name().toLowerCase(Locale.ROOT))
            : "";
%>
<!DOCTYPE html>
<html lang="<%= lang %>" data-role="user">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%= LocaleUtil.message(request, "user.home.meta.title") %></title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/app.css">
</head>
<body>

<div class="app-shell">

    <!-- Sidebar -->
    <aside class="sidebar">
        <div class="sidebar-header">
            <svg width="24" height="24"><use href="<%= ctx %>/assets/icons.svg#logo"></use></svg>
            <div class="sidebar-header-text">
                <span class="sidebar-name">starter core</span>
                <span class="sidebar-role-label mono"><%= LocaleUtil.message(request, "common.role.user_short") %></span>
            </div>
        </div>

        <nav class="sidebar-nav">
            <div class="nav-section mono"><%= LocaleUtil.message(request, "common.menu") %></div>

            <a href="<%= LocaleUtil.appendLanguage(ctx + "/user/home.jsp", request) %>" class="nav-item nav-item--active">
                <svg width="16" height="16"><use href="<%= ctx %>/assets/icons.svg#home"></use></svg>
                <%= LocaleUtil.message(request, "common.home") %>
            </a>

            <a href="<%= LocaleUtil.appendLanguage(ctx + "/user/profile.jsp", request) %>" class="nav-item">
                <svg width="16" height="16"><use href="<%= ctx %>/assets/icons.svg#user"></use></svg>
                <%= LocaleUtil.message(request, "common.profile") %>
            </a>

            <a href="#" class="nav-item">
                <svg width="16" height="16"><use href="<%= ctx %>/assets/icons.svg#settings"></use></svg>
                <%= LocaleUtil.message(request, "common.settings") %>
            </a>
        </nav>

        <div class="sidebar-footer">
            <div class="user-chip">
                <div class="avatar mono"><%= initials %></div>
                <div class="user-chip-info">
                    <div class="user-chip-name"><%= currentUser != null ? currentUser.getFullName() : "" %></div>
                    <div class="user-chip-email"><%= currentUser != null ? currentUser.getEmail() : "" %></div>
                </div>
                <a href="<%= LocaleUtil.appendLanguage(ctx + "/logout", request) %>" class="logout-btn" title="<%= LocaleUtil.message(request, "common.logout") %>">
                    <svg width="14" height="14"><use href="<%= ctx %>/assets/icons.svg#logout"></use></svg>
                </a>
            </div>
        </div>
    </aside>

    <!-- Main -->
    <main class="shell-main">

        <header class="page-header page-header--split">
            <div>
                <h1 class="page-title"><%= LocaleUtil.message(request, "user.home.title") %></h1>
                <p class="page-subtitle"><%= LocaleUtil.message(request, "user.home.subtitle") %></p>
            </div>
            <div class="page-header-actions">
                <div class="language-switcher">
                    <% for (Map.Entry<String, String> entry : supportedLanguages.entrySet()) { %>
                    <a class="language-switcher-link <%= entry.getKey().equals(lang) ? "is-active" : "" %>" href="<%= ctx %>/user/home.jsp?lang=<%= entry.getKey() %>"><img src="<%= ctx %>/assets/flags/<%= "sr".equals(entry.getKey()) ? "sr.svg" : "gb.svg" %>" alt="<%= entry.getValue() %>"><%= entry.getKey().toUpperCase(Locale.ROOT) %></a>
                    <% } %>
                </div>
            </div>
        </header>

        <div class="page-content">
            <div class="gap-grid">

                <!-- Welcome card -->
                <div class="panel">
                    <div class="panel-body-lg">
                        <div class="welcome-eyebrow mono"><%= LocaleUtil.message(request, "user.home.welcome.eyebrow") %></div>
                        <div class="welcome-title"><%= LocaleUtil.format(request, "user.home.welcome.title", fullName) %></div>
                        <div class="welcome-desc"><%= LocaleUtil.message(request, "user.home.welcome.description") %></div>

                        <div class="quick-grid">
                            <div class="quick-action quick-action--done">
                                <div class="quick-action-top">
                                    <span class="quick-step mono">01</span>
                                    <svg width="14" height="14" class="text-accent"><use href="<%= ctx %>/assets/icons.svg#check"></use></svg>
                                </div>
                                <div class="quick-title"><%= LocaleUtil.message(request, "user.home.quick.account.title") %></div>
                                <div class="quick-desc"><%= LocaleUtil.message(request, "user.home.quick.account.description") %></div>
                            </div>
                            <div class="quick-action">
                                <div class="quick-action-top">
                                    <span class="quick-step mono">02</span>
                                </div>
                                <div class="quick-title"><%= LocaleUtil.message(request, "user.home.quick.profile.title") %></div>
                                <div class="quick-desc"><%= LocaleUtil.message(request, "user.home.quick.profile.description") %></div>
                            </div>
                            <div class="quick-action quick-action--locked">
                                <div class="quick-action-top">
                                    <span class="quick-step mono">03</span>
                                </div>
                                <div class="quick-title"><%= LocaleUtil.message(request, "user.home.quick.team.title") %></div>
                                <div class="quick-desc"><%= LocaleUtil.message(request, "user.home.quick.team.description") %></div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- User info panel -->
                <div class="panel">
                    <div class="panel-body">
                        <div class="welcome-eyebrow mono"><%= LocaleUtil.message(request, "user.home.account.eyebrow") %></div>
                        <div class="info-grid">
                            <div>
                                <div class="info-item-label mono"><%= LocaleUtil.message(request, "common.full_name") %></div>
                                <div class="info-item-value"><%= currentUser != null ? currentUser.getFullName() : "" %></div>
                            </div>
                            <div>
                                <div class="info-item-label mono"><%= LocaleUtil.message(request, "common.email") %></div>
                                <div class="info-item-value"><%= currentUser != null ? currentUser.getEmail() : "" %></div>
                            </div>
                            <div>
                                <div class="info-item-label mono"><%= LocaleUtil.message(request, "common.role") %></div>
                                <div class="info-item-value"><%= roleLabel %></div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Empty state -->
                <div class="panel">
                    <div class="empty-state">
                        <div class="empty-icon">
                            <svg width="20" height="20"><use href="<%= ctx %>/assets/icons.svg#table"></use></svg>
                        </div>
                        <div class="empty-title"><%= LocaleUtil.message(request, "user.home.empty.title") %></div>
                        <div class="empty-desc"><%= LocaleUtil.message(request, "user.home.empty.description") %></div>
                    </div>
                </div>

            </div>
        </div>
    </main>

</div>

</body>
</html>
