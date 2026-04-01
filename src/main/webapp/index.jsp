<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Starter Core</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/app.css">
</head>
<body>
    <main class="page-shell">
        <section class="panel">
            <span class="eyebrow">Starter Template</span>
            <h1>Starter Core</h1>
            <p>Maven starter projekat za Java 17, JSP, JSF i MySQL na TomEE 10.</p>
            <p>Admin i superadmin imaju poseban JSF login i dashboard flow. Regular user ima poseban JSP login i svoj homepage.</p>
            <div class="actions">
                <a class="button" href="<%= request.getContextPath() %>/admin/login.xhtml">Admin Login</a>
                <a class="button button-secondary" href="<%= request.getContextPath() %>/login.jsp">User Login</a>
            </div>
        </section>
    </main>
</body>
</html>
