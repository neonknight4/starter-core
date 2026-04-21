<%@page import="com.itsinbox.starter.model.User"%>
<%@page import="com.itsinbox.starter.util.SessionKeys"%>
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
%>
<!DOCTYPE html>
<html lang="sr" data-role="user">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Početna — Starter Core</title>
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
                <span class="sidebar-role-label mono">user</span>
            </div>
        </div>

        <nav class="sidebar-nav">
            <div class="nav-section mono">MENU</div>

            <a href="#" class="nav-item nav-item--active">
                <svg width="16" height="16"><use href="<%= ctx %>/assets/icons.svg#home"></use></svg>
                Početna
            </a>

            <a href="<%= ctx %>/user/profile.jsp" class="nav-item">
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

    <!-- Main -->
    <main class="shell-main">

        <header class="page-header">
            <h1 class="page-title">Početna</h1>
            <p class="page-subtitle">Tvoj radni prostor.</p>
        </header>

        <div class="page-content">
            <div class="gap-grid">

                <!-- Welcome card -->
                <div class="panel">
                    <div class="panel-body-lg">
                        <div class="welcome-eyebrow mono">Prvi koraci</div>
                        <div class="welcome-title">
                            Dobrodošao, <%= currentUser != null ? currentUser.getFullName() : "korisniče" %>.
                        </div>
                        <div class="welcome-desc">
                            Ovo je tvoj radni prostor. Još je prazan — kad budemo imali više funkcionalnosti, pojaviće se ovde.
                        </div>

                        <div class="quick-grid">
                            <div class="quick-action quick-action--done">
                                <div class="quick-action-top">
                                    <span class="quick-step mono">01</span>
                                    <svg width="14" height="14" class="text-accent"><use href="<%= ctx %>/assets/icons.svg#check"></use></svg>
                                </div>
                                <div class="quick-title">Nalog kreiran</div>
                                <div class="quick-desc">Uspešno si se ulogovao</div>
                            </div>
                            <div class="quick-action">
                                <div class="quick-action-top">
                                    <span class="quick-step mono">02</span>
                                </div>
                                <div class="quick-title">Popuni profil</div>
                                <div class="quick-desc">Dodaj podatke o sebi</div>
                            </div>
                            <div class="quick-action quick-action--locked">
                                <div class="quick-action-top">
                                    <span class="quick-step mono">03</span>
                                </div>
                                <div class="quick-title">Pozovi tim</div>
                                <div class="quick-desc">Uskoro dostupno</div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- User info panel -->
                <div class="panel">
                    <div class="panel-body">
                        <div class="welcome-eyebrow mono">Podaci naloga</div>
                        <div class="info-grid">
                            <div>
                                <div class="info-item-label mono">Ime i prezime</div>
                                <div class="info-item-value"><%= currentUser != null ? currentUser.getFullName() : "" %></div>
                            </div>
                            <div>
                                <div class="info-item-label mono">Email</div>
                                <div class="info-item-value"><%= currentUser != null ? currentUser.getEmail() : "" %></div>
                            </div>
                            <div>
                                <div class="info-item-label mono">Uloga</div>
                                <div class="info-item-value"><%= currentUser != null ? currentUser.getRole().name() : "" %></div>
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
                        <div class="empty-title">Tvoj prostor je prazan</div>
                        <div class="empty-desc">
                            Ovde će se pojavljivati projekti, aktivnost i ostalo što budeš pravio.
                        </div>
                    </div>
                </div>

            </div>
        </div>
    </main>

</div>

</body>
</html>
