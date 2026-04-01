<%@page import="com.itsinbox.starter.model.User"%>
<%@page import="com.itsinbox.starter.web.SessionKeys"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    User currentUser = (User) session.getAttribute(SessionKeys.CURRENT_USER);
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>User Home</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/app.css">
</head>
<body>
    <main class="page-shell">
        <section class="panel">
            <span class="eyebrow">Regular User Area</span>
            <h1>User Homepage</h1>
            <div class="info-grid">
                <div>
                    <span class="muted">Ime</span>
                    <strong><%= currentUser != null ? currentUser.getFullName() : "" %></strong>
                </div>
                <div>
                    <span class="muted">Email</span>
                    <strong><%= currentUser != null ? currentUser.getEmail() : "" %></strong>
                </div>
                <div>
                    <span class="muted">Rola</span>
                    <strong><%= currentUser != null ? currentUser.getRole().name() : "" %></strong>
                </div>
            </div>
            <p>Ovo je početni homepage za regular user naloge.</p>
            <a class="button" href="<%= request.getContextPath() %>/logout">Logout</a>
        </section>
    </main>
</body>
</html>
