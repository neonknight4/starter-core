<%@page import="com.starter.util.LocaleUtil"%>
<%@page import="java.util.Locale"%>
<%@page import="java.util.Map"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="${lang}" data-role="user" data-theme="${theme}" data-ctx="${pageContext.request.contextPath}">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${i18n['profile.meta.title']}</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/assets/favicon.svg">
        <script src="${pageContext.request.contextPath}/assets/js/theme.js" defer></script>
    </head>
    <body>

        <div class="app-shell">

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
                    <a href="${pageContext.request.contextPath}/user/home?lang=${lang}" class="nav-item">
                        <svg width="16" height="16"><use href="${pageContext.request.contextPath}/assets/icons.svg#home"></use></svg>
                        ${i18n['common.home']}
                    </a>
                    <a href="${pageContext.request.contextPath}/user/profile?lang=${lang}" class="nav-item nav-item--active">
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

            <main class="shell-main">

                <header class="page-header page-header--split">
                    <div>
                        <h1 class="page-title">${i18n['profile.title']}</h1>
                        <p class="page-subtitle">${i18n['profile.subtitle']}</p>
                    </div>
                    <div class="page-header-actions">
                        <div class="language-switcher">
                            <%
                                @SuppressWarnings("unchecked")
                                java.util.Map<String, String> supportedLanguages = (java.util.Map<String, String>) request.getAttribute("supportedLanguages");
                                String lang = (String) request.getAttribute("lang");
                                for (java.util.Map.Entry<String, String> entry : supportedLanguages.entrySet()) {
                            %>
                            <a class="language-switcher-link <%= entry.getKey().equals(lang) ? "is-active" : ""%>" href="${pageContext.request.contextPath}/user/profile?lang=<%= entry.getKey()%>"><img src="${pageContext.request.contextPath}/assets/flags/<%= "sr".equals(entry.getKey()) ? "sr.svg" : "gb.svg"%>" alt="<%= entry.getValue()%>"><%= entry.getKey().toUpperCase(Locale.ROOT)%></a>
                            <% } %>
                        </div>
                    </div>
                </header>

                <div class="page-content">

                    <% if (request.getAttribute("avatarMsg") != null) { %>
                    <div class="${requestScope.avatarSuccess ? 'alert-success' : 'alert-error'}" style="margin-bottom:16px;">${requestScope.avatarMsg}</div>
                    <% } %>

                    <div class="profile-layout">

                        <!-- Avatar column -->
                        <div>
                            <div class="profile-avatar-card">
                                <div class="profile-avatar-eyebrow">${i18n['profile.avatar.eyebrow']}</div>

                                <div class="profile-avatar-preview">
                                    <% if (Boolean.TRUE.equals(request.getAttribute("hasAvatar"))) { %>
                                    <img src="${pageContext.request.contextPath}/avatar/${requestScope.userId}"
                                         style="width:100%;height:100%;object-fit:cover;"
                                         alt="${i18n['profile.avatar.alt']}">
                                    <% } else { %>
                                    <span class="profile-avatar-initials mono">${requestScope.userInitials}</span>
                                    <% } %>
                                </div>

                                <form method="post" action="${pageContext.request.contextPath}/upload-avatar?lang=${lang}" enctype="multipart/form-data">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <label class="profile-avatar-btn" for="avatarFile">
                                        <svg width="14" height="14"><use href="${pageContext.request.contextPath}/assets/icons.svg#upload"></use></svg>
                                        ${i18n['profile.avatar.choose']}
                                    </label>
                                    <input type="file" id="avatarFile" name="avatar"
                                           accept="image/jpeg,image/png,image/gif,image/webp"
                                           style="display:none"
                                           onchange="this.form.submit()">
                                </form>

                                <div class="profile-avatar-hint">${i18n['profile.avatar.allowed_formats.value']}</div>
                            </div>
                        </div>

                        <!-- Forms column -->
                        <div class="profile-layout-forms">

                            <!-- Lični podaci: fullname + email -->
                            <div class="panel">

                                <!-- Fullname form -->
                                <form method="post" action="${pageContext.request.contextPath}/update-profile?lang=${lang}">
                                    <input type="hidden" name="action" value="fullname">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <div class="form-section">
                                        <div class="form-section-header">
                                            <div class="form-section-title">${i18n['profile.fullname.eyebrow']}</div>
                                            <div class="form-section-desc">${i18n['profile.fullname.current']}: ${requestScope.userFullName}</div>
                                        </div>
                                        <div class="form-section-body">
                                            <% if (request.getAttribute("fullnameMsg") != null) { %>
                                            <div class="${requestScope.fullnameSuccess ? 'alert-success' : 'alert-error'}">${requestScope.fullnameMsg}</div>
                                            <% } %>
                                            <div class="field-group">
                                                <label class="field-label" for="fullName">${i18n['profile.fullname.new']}</label>
                                                <input class="field-input" type="text" id="fullName" name="fullName"
                                                       placeholder="${i18n['profile.fullname.placeholder']}" autocomplete="name" required>
                                            </div>
                                            <div>
                                                <button type="submit" class="btn-primary-sm">${i18n['profile.fullname.submit']}</button>
                                            </div>
                                        </div>
                                    </div>
                                </form>

                                <div class="form-divider"></div>

                                <!-- Email form -->
                                <form method="post" action="${pageContext.request.contextPath}/update-profile?lang=${lang}">
                                    <input type="hidden" name="action" value="email">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <div class="form-section">
                                        <div class="form-section-header">
                                            <div class="form-section-title">${i18n['profile.email.eyebrow']}</div>
                                            <div class="form-section-desc">${i18n['profile.email.current']}: ${requestScope.userEmail}</div>
                                        </div>
                                        <div class="form-section-body">
                                            <% if (request.getAttribute("emailMsg") != null) { %>
                                            <div class="${requestScope.emailSuccess ? 'alert-success' : 'alert-error'}">${requestScope.emailMsg}</div>
                                            <% } %>
                                            <div class="field-group">
                                                <label class="field-label" for="email">${i18n['profile.email.new']}</label>
                                                <input class="field-input" type="email" id="email" name="email"
                                                       placeholder="${i18n['profile.email.placeholder']}" autocomplete="email" required>
                                            </div>
                                            <div>
                                                <button type="submit" class="btn-primary-sm">${i18n['profile.email.submit']}</button>
                                            </div>
                                        </div>
                                    </div>
                                </form>

                            </div>

                            <!-- Promena lozinke -->
                            <div class="panel">
                                <form method="post" action="${pageContext.request.contextPath}/update-profile?lang=${lang}">
                                    <input type="hidden" name="action" value="password">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <div class="form-section">
                                        <div class="form-section-header">
                                            <div class="form-section-title">${i18n['profile.password.eyebrow']}</div>
                                        </div>
                                        <div class="form-section-body">
                                            <% if (request.getAttribute("passwordMsg") != null) { %>
                                            <div class="${requestScope.passwordSuccess ? 'alert-success' : 'alert-error'}">${requestScope.passwordMsg}</div>
                                            <% } %>
                                            <div class="field-group">
                                                <label class="field-label" for="currentPassword">${i18n['profile.password.current']}</label>
                                                <input class="field-input" type="password" id="currentPassword"
                                                       name="currentPassword" autocomplete="current-password" required>
                                            </div>
                                            <div class="field-grid-2">
                                                <div class="field-group">
                                                    <label class="field-label" for="newPassword">${i18n['profile.password.new']}</label>
                                                    <input class="field-input" type="password" id="newPassword"
                                                           name="newPassword" placeholder="${i18n['profile.password.placeholder']}"
                                                           autocomplete="new-password" required>
                                                </div>
                                                <div class="field-group">
                                                    <label class="field-label" for="confirmPassword">${i18n['profile.password.confirm']}</label>
                                                    <input class="field-input" type="password" id="confirmPassword"
                                                           name="confirmPassword" autocomplete="new-password" required>
                                                </div>
                                            </div>
                                            <div>
                                                <button type="submit" class="btn-primary-sm">${i18n['profile.password.submit']}</button>
                                            </div>
                                        </div>
                                    </div>
                                </form>
                            </div>

                        </div>
                    </div>
                </div>
            </main>

        </div>

    </body>
</html>
