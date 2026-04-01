<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Access Denied</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/app.css">
</head>
<body>
    <main class="page-shell">
        <section class="panel panel-narrow">
            <span class="eyebrow">403</span>
            <h1>Access denied</h1>
            <p>Nemaš dozvolu za ovu stranu.</p>
            <a class="button" href="<%= request.getContextPath() %>/index.jsp">Pocetna</a>
        </section>
    </main>
</body>
</html>
