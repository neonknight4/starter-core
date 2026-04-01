<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    String errorMessage = (String) request.getAttribute("errorMessage");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>User Login</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/app.css">
</head>
<body>
    <main class="page-shell">
        <section class="panel panel-narrow">
            <span class="eyebrow">Regular User</span>
            <h1>User Login</h1>
            <form method="post" action="<%= request.getContextPath() %>/login" class="stack">
                <% if (errorMessage != null) { %>
                    <div class="alert alert-error"><%= errorMessage %></div>
                <% } %>

                <label for="email">Email ili korisnicko ime</label>
                <input id="email" name="email" type="text" required>

                <label for="password">Password</label>
                <input id="password" name="password" type="password" required>

                <button type="submit" class="button">Login</button>
            </form>
            <p class="muted"><a href="<%= request.getContextPath() %>/index.jsp">Nazad na pocetnu</a></p>
        </section>
    </main>
</body>
</html>
