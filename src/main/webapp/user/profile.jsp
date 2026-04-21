<%@page import="com.itsinbox.starter.model.User"%>
<%@page import="com.itsinbox.starter.util.SessionKeys"%>
<%@page import="com.itsinbox.starter.dao.UserAvatarDao"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    User currentUser = (User) session.getAttribute(SessionKeys.CURRENT_USER);
    String ctx = request.getContextPath();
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
            case "changed":          emailMsg = "Email uspešno promenjen."; emailSuccess = true; break;
            case "taken":            emailMsg = "Ovaj email je već zauzet."; break;
            case "pass_changed":     passwordMsg = "Lozinka uspešno promenjena."; passwordSuccess = true; break;
            case "wrong_pass":       passwordMsg = "Pogrešna trenutna lozinka."; break;
            case "mismatch":         passwordMsg = "Lozinke se ne podudaraju."; break;
            case "short":            passwordMsg = "Lozinka mora imati najmanje 8 karaktera."; break;
            case "avatar_saved":     avatarMsg = "Profilna slika uspešno sačuvana."; avatarSuccess = true; break;
            case "avatar_too_large": avatarMsg = "Fajl je preveliki (max 2 MB)."; break;
            case "avatar_bad_type":  avatarMsg = "Format nije podržan (JPEG, PNG, GIF, WEBP)."; break;
            case "avatar_empty":     avatarMsg = "Nije odabran fajl."; break;
            case "blank":
                if ("email".equals(section)) emailMsg = "Email ne sme biti prazan.";
                else passwordMsg = "Sva polja su obavezna.";
                break;
            default:
                if ("email".equals(section)) emailMsg = "Greška. Pokušaj ponovo.";
                else if ("password".equals(section)) passwordMsg = "Greška. Pokušaj ponovo.";
                else avatarMsg = "Greška. Pokušaj ponovo.";
        }
    }
%>
<!DOCTYPE html>
<html lang="sr" data-role="user">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Moj profil — Starter Core</title>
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
                <span class="sidebar-role-label mono">user</span>
            </div>
        </div>

        <nav class="sidebar-nav">
            <div class="nav-section mono">MENU</div>
            <a href="<%= ctx %>/user/home.jsp" class="nav-item">
                <svg width="16" height="16"><use href="<%= ctx %>/assets/icons.svg#home"></use></svg>
                Početna
            </a>
            <a href="<%= ctx %>/user/profile.jsp" class="nav-item nav-item--active">
                <svg width="16" height="16"><use href="<%= ctx %>/assets/icons.svg#user"></use></svg>
                Profil
            </a>
            <a href="#" class="nav-item">
                <svg width="16" height="16"><use href="<%= ctx %>/assets/icons.svg#settings"></use></svg>
                Podešavanja
            </a>
        </nav>

        <div class="sidebar-footer">
            <div class="user-chip">
                <div class="avatar mono"><%= initials %></div>
                <div class="user-chip-info">
                    <div class="user-chip-name"><%= currentUser != null ? currentUser.getFullName() : "" %></div>
                    <div class="user-chip-email"><%= currentUser != null ? currentUser.getEmail() : "" %></div>
                </div>
                <a href="<%= ctx %>/logout" class="logout-btn" title="Odjava">
                    <svg width="14" height="14"><use href="<%= ctx %>/assets/icons.svg#logout"></use></svg>
                </a>
            </div>
        </div>
    </aside>

    <main class="shell-main">

        <header class="page-header">
            <h1 class="page-title">Moj profil</h1>
            <p class="page-subtitle">Podešavanja naloga i bezbednosti.</p>
        </header>

        <div class="page-content">
            <div class="gap-grid">

                <!-- Avatar panel -->
                <div class="panel">
                    <div class="panel-body">
                        <div class="welcome-eyebrow mono">Profilna slika</div>

                        <% if (avatarMsg != null) { %>
                        <div class="<%= avatarSuccess ? "alert-success" : "alert-error" %>"><%= avatarMsg %></div>
                        <% } %>

                        <div class="avatar-panel">
                            <div>
                                <% if (hasAvatar) { %>
                                <img src="<%= ctx %>/avatar/<%= currentUser.getId() %>"
                                     class="avatar-img avatar-lg" alt="Profilna slika">
                                <% } else { %>
                                <div class="avatar avatar-lg mono"><%= initials %></div>
                                <% } %>
                            </div>
                            <div class="avatar-panel-info">
                                <div>
                                    <div class="info-item-label mono">Ime i prezime</div>
                                    <div class="info-item-value"><%= currentUser != null ? currentUser.getFullName() : "" %></div>
                                </div>
                                <div>
                                    <div class="info-item-label mono">Dozvoljeni formati</div>
                                    <div class="info-item-value">JPEG, PNG, GIF, WEBP &mdash; max 2 MB</div>
                                </div>
                                <form method="post" action="<%= ctx %>/upload-avatar"
                                      enctype="multipart/form-data" class="form-stack">
                                    <div class="field-group">
                                        <label class="field-label" for="avatarFile">Odaberi sliku</label>
                                        <input class="field-input" type="file" id="avatarFile" name="avatar"
                                               accept="image/jpeg,image/png,image/gif,image/webp">
                                    </div>
                                    <div>
                                        <button type="submit" class="btn-primary-sm">Postavi sliku</button>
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
                            <div class="welcome-eyebrow mono">Email adresa</div>

                            <% if (emailMsg != null) { %>
                            <div class="<%= emailSuccess ? "alert-success" : "alert-error" %>"><%= emailMsg %></div>
                            <% } %>

                            <div class="info-grid">
                                <div>
                                    <div class="info-item-label mono">Trenutni email</div>
                                    <div class="info-item-value"><%= currentUser != null ? currentUser.getEmail() : "" %></div>
                                </div>
                            </div>

                            <form method="post" action="<%= ctx %>/update-profile" class="form-stack">
                                <input type="hidden" name="action" value="email">
                                <div class="field-group">
                                    <label class="field-label" for="email">Novi email</label>
                                    <input class="field-input" type="email" id="email" name="email"
                                           placeholder="novi@example.com" autocomplete="email" required>
                                </div>
                                <div>
                                    <button type="submit" class="btn-primary-sm">Promeni email</button>
                                </div>
                            </form>
                        </div>
                    </div>

                    <!-- Password -->
                    <div class="panel">
                        <div class="panel-body">
                            <div class="welcome-eyebrow mono">Lozinka</div>

                            <% if (passwordMsg != null) { %>
                            <div class="<%= passwordSuccess ? "alert-success" : "alert-error" %>"><%= passwordMsg %></div>
                            <% } %>

                            <form method="post" action="<%= ctx %>/update-profile" class="form-stack">
                                <input type="hidden" name="action" value="password">
                                <div class="field-group">
                                    <label class="field-label" for="currentPassword">Trenutna lozinka</label>
                                    <input class="field-input" type="password" id="currentPassword"
                                           name="currentPassword" autocomplete="current-password" required>
                                </div>
                                <div class="field-group">
                                    <label class="field-label" for="newPassword">Nova lozinka</label>
                                    <input class="field-input" type="password" id="newPassword"
                                           name="newPassword" placeholder="Najmanje 8 karaktera"
                                           autocomplete="new-password" required>
                                </div>
                                <div class="field-group">
                                    <label class="field-label" for="confirmPassword">Potvrdi lozinku</label>
                                    <input class="field-input" type="password" id="confirmPassword"
                                           name="confirmPassword" autocomplete="new-password" required>
                                </div>
                                <div>
                                    <button type="submit" class="btn-primary-sm">Promeni lozinku</button>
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
