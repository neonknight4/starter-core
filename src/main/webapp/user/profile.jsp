<%@page import="com.itsinbox.starter.dao.UserAvatarDao"%>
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
            case "blank":
                if ("email".equals(section)) emailMsg = LocaleUtil.message(request, "profile.email.blank");
                else passwordMsg = LocaleUtil.message(request, "profile.password.blank");
                break;
            default:
                if ("email".equals(section)) emailMsg = LocaleUtil.message(request, "common.error.retry");
                else if ("password".equals(section)) passwordMsg = LocaleUtil.message(request, "common.error.retry");
                else avatarMsg = LocaleUtil.message(request, "common.error.retry");
        }
    }
    String roleLabel = currentUser != null && currentUser.getRole() != null
            ? LocaleUtil.message(request, "role." + currentUser.getRole().name().toLowerCase(Locale.ROOT))
            : "";
%>
<!DOCTYPE html>
<html lang="<%= lang %>" data-role="user">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%= LocaleUtil.message(request, "profile.meta.title") %></title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/app.css">
</head>
<body>

<div class="app-shell">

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
            <a href="<%= LocaleUtil.appendLanguage(ctx + "/user/home.jsp", request) %>" class="nav-item">
                <svg width="16" height="16"><use href="<%= ctx %>/assets/icons.svg#home"></use></svg>
                <%= LocaleUtil.message(request, "common.home") %>
            </a>
            <a href="<%= LocaleUtil.appendLanguage(ctx + "/user/profile.jsp", request) %>" class="nav-item nav-item--active">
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

    <main class="shell-main">

        <header class="page-header page-header--split">
            <div>
                <h1 class="page-title"><%= LocaleUtil.message(request, "profile.title") %></h1>
                <p class="page-subtitle"><%= LocaleUtil.message(request, "profile.subtitle") %></p>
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
                        <div class="welcome-eyebrow mono"><%= LocaleUtil.message(request, "profile.avatar.eyebrow") %></div>

                        <% if (avatarMsg != null) { %>
                        <div class="<%= avatarSuccess ? "alert-success" : "alert-error" %>"><%= avatarMsg %></div>
                        <% } %>

                        <div class="avatar-panel">
                            <div>
                                <% if (hasAvatar) { %>
                                <img src="<%= ctx %>/avatar/<%= currentUser.getId() %>"
                                     class="avatar-img avatar-lg" alt="<%= LocaleUtil.message(request, "profile.avatar.alt") %>">
                                <% } else { %>
                                <div class="avatar avatar-lg mono"><%= initials %></div>
                                <% } %>
                            </div>
                            <div class="avatar-panel-info">
                                <div>
                                    <div class="info-item-label mono"><%= LocaleUtil.message(request, "common.full_name") %></div>
                                    <div class="info-item-value"><%= currentUser != null ? currentUser.getFullName() : "" %></div>
                                </div>
                                <div>
                                    <div class="info-item-label mono"><%= LocaleUtil.message(request, "profile.avatar.allowed_formats.label") %></div>
                                    <div class="info-item-value"><%= LocaleUtil.message(request, "profile.avatar.allowed_formats.value") %></div>
                                </div>
                                <form method="post" action="<%= ctx %>/upload-avatar?lang=<%= lang %>"
                                      enctype="multipart/form-data" class="form-stack">
                                    <div class="field-group">
                                        <label class="field-label" for="avatarFile"><%= LocaleUtil.message(request, "profile.avatar.choose") %></label>
                                        <input class="field-input" type="file" id="avatarFile" name="avatar"
                                               accept="image/jpeg,image/png,image/gif,image/webp">
                                    </div>
                                    <div>
                                        <button type="submit" class="btn-primary-sm"><%= LocaleUtil.message(request, "profile.avatar.submit") %></button>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Email + Password side by side -->
                <div class="dashboard-summary-grid">

                    <!-- Email -->
                    <div class="panel">
                        <div class="panel-body">
                            <div class="welcome-eyebrow mono"><%= LocaleUtil.message(request, "profile.email.eyebrow") %></div>

                            <% if (emailMsg != null) { %>
                            <div class="<%= emailSuccess ? "alert-success" : "alert-error" %>"><%= emailMsg %></div>
                            <% } %>

                            <div class="info-grid">
                                <div>
                                    <div class="info-item-label mono"><%= LocaleUtil.message(request, "profile.email.current") %></div>
                                    <div class="info-item-value"><%= currentUser != null ? currentUser.getEmail() : "" %></div>
                                </div>
                            </div>

                            <form method="post" action="<%= ctx %>/update-profile?lang=<%= lang %>" class="form-stack">
                                <input type="hidden" name="action" value="email">
                                <div class="field-group">
                                    <label class="field-label" for="email"><%= LocaleUtil.message(request, "profile.email.new") %></label>
                                    <input class="field-input" type="email" id="email" name="email"
                                           placeholder="<%= LocaleUtil.message(request, "profile.email.placeholder") %>" autocomplete="email" required>
                                </div>
                                <div>
                                    <button type="submit" class="btn-primary-sm"><%= LocaleUtil.message(request, "profile.email.submit") %></button>
                                </div>
                            </form>
                        </div>
                    </div>

                    <!-- Password -->
                    <div class="panel">
                        <div class="panel-body">
                            <div class="welcome-eyebrow mono"><%= LocaleUtil.message(request, "profile.password.eyebrow") %></div>

                            <% if (passwordMsg != null) { %>
                            <div class="<%= passwordSuccess ? "alert-success" : "alert-error" %>"><%= passwordMsg %></div>
                            <% } %>

                            <form method="post" action="<%= ctx %>/update-profile?lang=<%= lang %>" class="form-stack">
                                <input type="hidden" name="action" value="password">
                                <div class="field-group">
                                    <label class="field-label" for="currentPassword"><%= LocaleUtil.message(request, "profile.password.current") %></label>
                                    <input class="field-input" type="password" id="currentPassword"
                                           name="currentPassword" autocomplete="current-password" required>
                                </div>
                                <div class="field-group">
                                    <label class="field-label" for="newPassword"><%= LocaleUtil.message(request, "profile.password.new") %></label>
                                    <input class="field-input" type="password" id="newPassword"
                                           name="newPassword" placeholder="<%= LocaleUtil.message(request, "profile.password.placeholder") %>"
                                           autocomplete="new-password" required>
                                </div>
                                <div class="field-group">
                                    <label class="field-label" for="confirmPassword"><%= LocaleUtil.message(request, "profile.password.confirm") %></label>
                                    <input class="field-input" type="password" id="confirmPassword"
                                           name="confirmPassword" autocomplete="new-password" required>
                                </div>
                                <div>
                                    <button type="submit" class="btn-primary-sm"><%= LocaleUtil.message(request, "profile.password.submit") %></button>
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
