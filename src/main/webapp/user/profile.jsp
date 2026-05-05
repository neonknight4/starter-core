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
    @SuppressWarnings("unchecked")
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
        hasAvatar = new UserAvatarDao().findByUserId(currentUser.getId()) != null;
    } catch (Exception ignored) {
    }

    String section = request.getParameter("section");
    String msg = request.getParameter("msg");

    String emailMsg = null;
    boolean emailSuccess = false;
    String passwordMsg = null;
    boolean passwordSuccess = false;
    String avatarMsg = null;
    boolean avatarSuccess = false;
    String fullnameMsg = null;
    boolean fullnameSuccess = false;

    if (msg != null) {
        switch (msg) {
            case "changed":
                emailMsg = LocaleUtil.message(request, "profile.email.changed");
                emailSuccess = true;
                break;
            case "taken":
                emailMsg = LocaleUtil.message(request, "profile.email.taken");
                break;
            case "pass_changed":
                passwordMsg = LocaleUtil.message(request, "profile.password.changed");
                passwordSuccess = true;
                break;
            case "wrong_pass":
                passwordMsg = LocaleUtil.message(request, "profile.password.wrong_current");
                break;
            case "mismatch":
                passwordMsg = LocaleUtil.message(request, "profile.password.mismatch");
                break;
            case "short":
                passwordMsg = LocaleUtil.message(request, "profile.password.short");
                break;
            case "avatar_saved":
                avatarMsg = LocaleUtil.message(request, "profile.avatar.saved");
                avatarSuccess = true;
                break;
            case "avatar_too_large":
                avatarMsg = LocaleUtil.message(request, "profile.avatar.too_large");
                break;
            case "avatar_bad_type":
                avatarMsg = LocaleUtil.message(request, "profile.avatar.bad_type");
                break;
            case "avatar_empty":
                avatarMsg = LocaleUtil.message(request, "profile.avatar.empty");
                break;
            case "fn_changed":
                fullnameMsg = LocaleUtil.message(request, "profile.fullname.changed");
                fullnameSuccess = true;
                break;
            case "blank":
                if ("email".equals(section)) {
                    emailMsg = LocaleUtil.message(request, "profile.email.blank");
                } else if ("fullname".equals(section)) {
                    fullnameMsg = LocaleUtil.message(request, "profile.fullname.blank");
                } else {
                    passwordMsg = LocaleUtil.message(request, "profile.password.blank");
                }
                break;
            default:
                if ("email".equals(section)) {
                    emailMsg = LocaleUtil.message(request, "common.error.retry");
                } else if ("password".equals(section)) {
                    passwordMsg = LocaleUtil.message(request, "common.error.retry");
                } else if ("fullname".equals(section)) {
                    fullnameMsg = LocaleUtil.message(request, "common.error.retry");
                } else {
                    avatarMsg = LocaleUtil.message(request, "common.error.retry");
                }
        }
    }
%>
<!DOCTYPE html>
<html lang="${lang}" data-role="user">
    <head>
        <script>(function(){var t=localStorage.getItem('starter-theme');if(t)document.documentElement.setAttribute('data-theme',t);})();</script>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${i18n['profile.meta.title']}</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="<%= ctx%>/assets/css/app.css">
        <link rel="icon" type="image/svg+xml" href="<%= ctx%>/assets/favicon.svg">
        <script src="<%= ctx%>/assets/js/theme.js" defer></script>
    </head>
    <body>

        <div class="app-shell">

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
                    <a href="<%= ctx%>/user/home.jsp?lang=${lang}" class="nav-item">
                        <svg width="16" height="16"><use href="<%= ctx%>/assets/icons.svg#home"></use></svg>
                        ${i18n['common.home']}
                    </a>
                    <a href="<%= ctx%>/user/profile.jsp?lang=${lang}" class="nav-item nav-item--active">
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

            <main class="shell-main">

                <header class="page-header page-header--split">
                    <div>
                        <h1 class="page-title">${i18n['profile.title']}</h1>
                        <p class="page-subtitle">${i18n['profile.subtitle']}</p>
                    </div>
                    <div class="page-header-actions">
                        <div class="language-switcher">
                            <% for (Map.Entry<String, String> entry : supportedLanguages.entrySet()) {%>
                            <a class="language-switcher-link <%= entry.getKey().equals(lang) ? "is-active" : ""%>" href="<%= ctx%>/user/profile.jsp?lang=<%= entry.getKey()%>"><img src="<%= ctx%>/assets/flags/<%= "sr".equals(entry.getKey()) ? "sr.svg" : "gb.svg"%>" alt="<%= entry.getValue()%>"><%= entry.getKey().toUpperCase(Locale.ROOT)%></a>
                                <% } %>
                        </div>
                    </div>
                </header>

                <div class="page-content">

                    <% if (avatarMsg != null) {%>
                    <div class="<%= avatarSuccess ? "alert-success" : "alert-error"%>" style="margin-bottom:16px;"><%= avatarMsg%></div>
                    <% } %>

                    <div class="profile-layout">

                        <!-- Avatar column -->
                        <div>
                            <div class="profile-avatar-card">
                                <div class="profile-avatar-eyebrow">${i18n['profile.avatar.eyebrow']}</div>

                                <div class="profile-avatar-preview">
                                    <% if (hasAvatar) {%>
                                    <img src="<%= ctx%>/avatar/<%= currentUser.getId()%>"
                                         style="width:100%;height:100%;object-fit:cover;"
                                         alt="${i18n['profile.avatar.alt']}">
                                    <% } else {%>
                                    <span class="profile-avatar-initials mono"><%= initials%></span>
                                    <% }%>
                                </div>

                                <form method="post" action="<%= ctx%>/upload-avatar?lang=${lang}" enctype="multipart/form-data">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <label class="profile-avatar-btn" for="avatarFile">
                                        <svg width="14" height="14"><use href="<%= ctx%>/assets/icons.svg#upload"></use></svg>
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
                                <form method="post" action="<%= ctx%>/update-profile?lang=${lang}">
                                    <input type="hidden" name="action" value="fullname">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <div class="form-section">
                                        <div class="form-section-header">
                                            <div class="form-section-title">${i18n['profile.fullname.eyebrow']}</div>
                                            <div class="form-section-desc">${i18n['profile.fullname.current']}: <%= currentUser != null ? currentUser.getFullName() : ""%></div>
                                        </div>
                                        <div class="form-section-body">
                                            <% if (fullnameMsg != null) {%>
                                            <div class="<%= fullnameSuccess ? "alert-success" : "alert-error"%>"><%= fullnameMsg%></div>
                                            <% }%>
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
                                <form method="post" action="<%= ctx%>/update-profile?lang=${lang}">
                                    <input type="hidden" name="action" value="email">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <div class="form-section">
                                        <div class="form-section-header">
                                            <div class="form-section-title">${i18n['profile.email.eyebrow']}</div>
                                            <div class="form-section-desc">${i18n['profile.email.current']}: <%= currentUser != null ? currentUser.getEmail() : ""%></div>
                                        </div>
                                        <div class="form-section-body">
                                            <% if (emailMsg != null) {%>
                                            <div class="<%= emailSuccess ? "alert-success" : "alert-error"%>"><%= emailMsg%></div>
                                            <% }%>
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
                                <form method="post" action="<%= ctx%>/update-profile?lang=${lang}">
                                    <input type="hidden" name="action" value="password">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <div class="form-section">
                                        <div class="form-section-header">
                                            <div class="form-section-title">${i18n['profile.password.eyebrow']}</div>
                                        </div>
                                        <div class="form-section-body">
                                            <% if (passwordMsg != null) {%>
                                            <div class="<%= passwordSuccess ? "alert-success" : "alert-error"%>"><%= passwordMsg%></div>
                                            <% }%>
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
