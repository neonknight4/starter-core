package com.starter.servlet;

import com.starter.model.User;
import com.starter.service.AuthService;
import com.starter.util.LocaleUtil;
import com.starter.util.SessionKeys;
import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {
    
    private final AuthService authService = new AuthService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String identifier = request.getParameter("identifier");
        String password = request.getParameter("password");

        try {
            User user = authService.loginAnyUser(identifier, password);
            if (user == null) {
                request.setAttribute("errorMessage", LocaleUtil.message(request, "user.login.error.invalid"));
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            HttpSession old = request.getSession(false);
            if (old != null) old.invalidate();
            HttpSession session = request.getSession(true);
            session.setAttribute(SessionKeys.CURRENT_USER, user);

            String redirectTarget = user.isMustChangePassword()
                    ? "/user/complete-profile.jsp"
                    : "/user/home.jsp";
            response.sendRedirect(request.getContextPath() + redirectTarget);
        } catch (SQLException ex) {
            throw new ServletException("Login failed.", ex);
        }
    }
}
