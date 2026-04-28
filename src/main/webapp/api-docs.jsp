<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>starter-core — API Docs</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/swagger-ui-dist@5/swagger-ui.css">
        <style>
            body {
                margin: 0;
                background: #161b22;
            }
            .swagger-ui .topbar {
                display: none;
            }
            .swagger-ui {
                background: #161b22;
            }
            .swagger-ui .info .title {
                color: #e6edf3;
            }
        </style>
    </head>
    <body>
        <div id="swagger-ui"></div>
        <script src="https://cdn.jsdelivr.net/npm/swagger-ui-dist@5/swagger-ui-bundle.js"></script>
        <script>
    const ctxPath = '${pageContext.request.contextPath}';
    SwaggerUIBundle({
        url: ctxPath + '/assets/openapi.yaml',
        dom_id: '#swagger-ui',
        deepLinking: true,
        presets: [SwaggerUIBundle.presets.apis, SwaggerUIBundle.SwaggerUIStandalonePreset],
        layout: 'BaseLayout',
        tryItOutEnabled: true,
        requestInterceptor: function (req) {
            if (req.url && req.url.startsWith('/') && !req.url.startsWith('//')) {
                req.url = ctxPath + req.url;
            }
            return req;
        }
    });
        </script>
    </body>
</html>
