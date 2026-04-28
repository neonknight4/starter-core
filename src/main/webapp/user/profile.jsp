<%@page import="com.starter.dao.UserAvatarDao"%>
<%@page import="com.starter.model.User"%>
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
        if (parts.length >= 2) initials = String.valueOf(parts[0].charAt(0)) + parts[1].charAt(0);
        else if (parts.length == 1 && parts[0].length() > 0) initials = String.valueOf(parts[0].charAt(0));
    }
    initials = initials.toUpperCase();

    boolean hasAvatar = false;
    try {
        hasAvatar = new UserAvatarDao().findByUserId(currentUser.getId()) != null;
    } catch (Exception ignored) {}

    String section = request.getParameter("section");
    String msg = request.getParameter("msg");

    String emailMsg = null; boolean emailSuccess = false;
    String passwordMsg = null; boolean passwordSuccess = false;
    String avatarMsg = null; boolean avatarSuccess = false;
    String fullnameMsg = null; boolean fullnameSuccess = false;

    if (msg != null) {
        switch (msg) {
            case "changed":          emailMsg = LocaleUtil.message(request, "profile.email.changed"); emailSuccess = true; break;
            case "taken":            emailMsg = LocaleUtil.message(request, "profile.email.taken"); break;
            case "pass_changed":     passwordMsg = LocaleUtil.message(request, "profile.password.changed"); passwordSuccess = true; break;
            case "wrong_pass":       passwordMsg = LocaleUtil.message(request, "profile.password.wrong_current"); break;
            case "mismatch":         passwordMsg = LocaleUtil.message(request, "profile.password.mismatch"); break;
            case "short":            passwordMsg = LocaleUtil.message(request, "profile.password.short"); break;
            case "avatar_saved":     avatarMsg = LocaleUtil.message(request, "profile.avatar.saved"); avatarSuccess = true; break;
            case "avatar_too_large": avatarMsg = LocaleUtil.message(request, "profile.avatar.too_large"); break;
            case "avatar_bad_type":  avatarMsg = LocaleUtil.message(request, "profile.avatar.bad_type"); break;
            case "avatar_empty":     avatarMsg = LocaleUtil.message(request, "profile.avatar.empty"); break;
            case "fn_changed":       fullnameMsg = LocaleUtil.message(request, "profile.fullname.changed"); fullnameSuccess = true; break;
            case "blank":
                if ("email".equals(section)) emailMsg = LocaleUtil.message(request, "profile.email.blank");
                else if ("fullname".equals(section)) fullnameMsg = LocaleUtil.message(request, "profile.fullname.blank");
                else passwordMsg = LocaleUtil.message(request, "profile.password.blank");
                break;
            default:
                if ("email".equals(section)) emailMsg = LocaleUtil.message(request, "common.error.retry");
                else if ("password".equals(section)) passwordMsg = LocaleUtil.message(request, "common.error.retry");
                else if ("fullname".equals(section)) fullnameMsg = LocaleUtil.message(request, "common.error.retry");
                else avatarMsg = LocaleUtil.message(request, "common.error.retry");
        }
    }
    String roleLabel = currentUser != null && currentUser.getRole() != null
            ? LocaleUtil.message(request, "role." + currentUser.getRole().name().toLowerCase(Locale.ROOT))
            : "";
%>
<!DOCTYPE html>
<html lang="${lang}" data-role="user">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${i18n['profile.meta.title']}</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/app.css">
    <link rel="icon" type="image/svg+xml" href="<%= ctx %>/assets/favicon.svg">
</head>
<body>

<div class="app-shell">

    <aside class="sidebar">
        <div class="sidebar-header">
            <svg width="24" height="24"><use href="<%= ctx %>/assets/icons.svg#logo"></use></svg>
            <div class="sidebar-header-text">
                <span class="sidebar-name">starter core</span>
                <span class="sidebar-role-label mono">${i18n['common.role.user_short']}</span>
            </div>
        </div>

        <nav class="sidebar-nav">
            <div class="nav-section mono">${i18n['common.menu']}</div>
            <a href="<%= ctx %>/user/home.jsp?lang=${lang}" class="nav-item">
                <svg width="16" height="16"><use href="<%= ctx %>/assets/icons.svg#home"></use></svg>
                ${i18n['common.home']}
            </a>
            <a href="<%= ctx %>/user/profile.jsp?lang=${lang}" class="nav-item nav-item--active">
                <svg width="16" height="16"><use href="<%= ctx %>/assets/icons.svg#user"></use></svg>
                ${i18n['common.profile']}
            </a>
            <a href="#" class="nav-item">
                <svg width="16" height="16"><use href="<%= ctx %>/assets/icons.svg#settings"></use></svg>
                ${i18n['common.settings']}
            </a>
        </nav>

        <div class="sidebar-footer">
            <div class="user-chip">
                <% if (hasAvatar) { %>
                <img src="<%= ctx %>/avatar/<%= currentUser.getId() %>" class="avatar-img-sm" alt="<%= initials %>">
                <% } else { %>
                <div class="avatar mono"><%= initials %></div>
                <% } %>
                <div class="user-chip-info">
                    <div class="user-chip-name"><%= currentUser != null ? currentUser.getFullName() : "" %></div>
                    <div class="user-chip-email"><%= currentUser != null ? currentUser.getEmail() : "" %></div>
                </div>
                <a href="<%= ctx %>/logout?lang=${lang}" class="logout-btn" title="${i18n['common.logout']}">
                    <svg width="14" height="14"><use href="<%= ctx %>/assets/icons.svg#logout"></use></svg>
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
                    <% for (Map.Entry<String, String> entry : supportedLanguages.entrySet()) { %>
                    <a class="language-switcher-link <%= entry.getKey().equals(lang) ? "is-active" : "" %>" href="<%= ctx %>/user/profile.jsp?lang=<%= entry.getKey() %>"><img src="<%= ctx %>/assets/flags/<%= "sr".equals(entry.getKey()) ? "sr.svg" : "gb.svg" %>" alt="<%= entry.getValue() %>"><%= entry.getKey().toUpperCase(Locale.ROOT) %></a>
                    <% } %>
                </div>
            </div>
        </header>

        <div class="page-content">
            <div class="gap-grid">

                <!-- Avatar panel -->
                <div class="panel">
                    <div class="panel-body">
                        <div class="welcome-eyebrow mono">${i18n['profile.avatar.eyebrow']}</div>

                        <% if (avatarMsg != null) { %>
                        <div class="<%= avatarSuccess ? "alert-success" : "alert-error" %>"><%= avatarMsg %></div>
                        <% } %>

                        <div class="avatar-panel">
                            <div>
                                <% if (hasAvatar) { %>
                                <img src="<%= ctx %>/avatar/<%= currentUser.getId() %>"
                                     class="avatar-img avatar-lg" alt="${i18n['profile.avatar.alt']}">
                                <% } else { %>
                                <div class="avatar avatar-lg mono"><%= initials %></div>
                                <% } %>
                            </div>
                            <div class="avatar-panel-info">
                                <div>
                                    <div class="info-item-label mono">${i18n['common.full_name']}</div>
                                    <div class="info-item-value"><%= currentUser != null ? currentUser.getFullName() : "" %></div>
                                </div>
                                <div>
                                    <div class="info-item-label mono">${i18n['profile.avatar.allowed_formats.label']}</div>
                                    <div class="info-item-value">${i18n['profile.avatar.allowed_formats.value']}</div>
                                </div>
                                <form method="post" action="<%= ctx %>/upload-avatar?lang=${lang}"
                                      enctype="multipart/form-data" class="form-stack">
                                    <div class="field-group">
                                        <label class="field-label" for="avatarFile">${i18n['profile.avatar.choose']}</label>
                                        <input class="field-input" type="file" id="avatarFile" name="avatar"
                                               accept="image/jpeg,image/png,image/gif,image/webp">
                                    </div>
                                    <div>
                                        <button type="submit" class="btn-primary-sm">${i18n['profile.avatar.submit']}</button>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Full name panel -->
                <div class="panel">
                    <div class="panel-body">
                        <div class="welcome-eyebrow mono">${i18n['profile.fullname.eyebrow']}</div>

                        <% if (fullnameMsg != null) { %>
                        <div class="<%= fullnameSuccess ? "alert-success" : "alert-error" %>"><%= fullnameMsg %></div>
                        <% } %>

                        <div class="info-grid">
                            <div>
                                <div class="info-item-label mono">${i18n['profile.fullname.current']}</div>
                                <div class="info-item-value"><%= currentUser != null ? currentUser.getFullName() : "" %></div>
                            </div>
                        </div>

                        <form method="post" action="<%= ctx %>/update-profile?lang=${lang}" class="form-stack">
                            <input type="hidden" name="action" value="fullname">
                            <div class="field-group">
                                <label class="field-label" for="fullName">${i18n['profile.fullname.new']}</label>
                                <input class="field-input" type="text" id="fullName" name="fullName"
                                       placeholder="${i18n['profile.fullname.placeholder']}" autocomplete="name" required>
                            </div>
                            <div>
                                <button type="submit" class="btn-primary-sm">${i18n['profile.fullname.submit']}</button>
                            </div>
                        </form>
                    </div>
                </div>

                <!-- Email + Password side by side -->
                <div class="dashboard-summary-grid">

                    <!-- Email -->
                    <div class="panel">
                        <div class="panel-body">
                            <div class="welcome-eyebrow mono">${i18n['profile.email.eyebrow']}</div>

                            <% if (emailMsg != null) { %>
                            <div class="<%= emailSuccess ? "alert-success" : "alert-error" %>"><%= emailMsg %></div>
                            <% } %>

                            <div class="info-grid">
                                <div>
                                    <div class="info-item-label mono">${i18n['profile.email.current']}</div>
                                    <div class="info-item-value"><%= currentUser != null ? currentUser.getEmail() : "" %></div>
                                </div>
                            </div>

                            <form method="post" action="<%= ctx %>/update-profile?lang=${lang}" class="form-stack">
                                <input type="hidden" name="action" value="email">
                                <div class="field-group">
                                    <label class="field-label" for="email">${i18n['profile.email.new']}</label>
                                    <input class="field-input" type="email" id="email" name="email"
                                           placeholder="${i18n['profile.email.placeholder']}" autocomplete="email" required>
                                </div>
                                <div>
                                    <button type="submit" class="btn-primary-sm">${i18n['profile.email.submit']}</button>
                                </div>
                            </form>
                        </div>
                    </div>

                    <!-- Password -->
                    <div class="panel">
                        <div class="panel-body">
                            <div class="welcome-eyebrow mono">${i18n['profile.password.eyebrow']}</div>

                            <% if (passwordMsg != null) { %>
                            <div class="<%= passwordSuccess ? "alert-success" : "alert-error" %>"><%= passwordMsg %></div>
                            <% } %>

                            <form method="post" action="<%= ctx %>/update-profile?lang=${lang}" class="form-stack">
                                <input type="hidden" name="action" value="password">
                                <div class="field-group">
                                    <label class="field-label" for="currentPassword">${i18n['profile.password.current']}</label>
                                    <input class="field-input" type="password" id="currentPassword"
                                           name="currentPassword" autocomplete="current-password" required>
                                </div>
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
                                <div>
                                    <button type="submit" class="btn-primary-sm">${i18n['profile.password.submit']}</button>
                                </div>
                            </form>
                        </div>
                    </div>

                </div>

            </div>
        </div>
    </main>

</div>

</body>
</html>
