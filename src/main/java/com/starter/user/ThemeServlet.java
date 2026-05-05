package com.starter.user;

import com.starter.util.SessionKeys;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/update-theme")
public class ThemeServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(SessionKeys.CURRENT_USER) == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String theme = request.getParameter("theme");
        if (!"light".equals(theme) && !"dark".equals(theme)) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        session.setAttribute(SessionKeys.THEME, theme);
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
