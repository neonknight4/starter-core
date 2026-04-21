package com.itsinbox.starter.servlet;

import com.itsinbox.starter.model.User;
import com.itsinbox.starter.service.UserService;
import com.itsinbox.starter.util.SessionKeys;
import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "CompleteProfileServlet", urlPatterns = "/complete-profile")
public class CompleteProfileServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(SessionKeys.CURRENT_USER);

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (isBlank(newPassword) || isBlank(confirmPassword)) {
            request.setAttribute("errorMessage", "Oba polja su obavezna.");
            request.getRequestDispatcher("/user/complete-profile.jsp").forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("errorMessage", "Lozinke se ne podudaraju.");
            request.getRequestDispatcher("/user/complete-profile.jsp").forward(request, response);
            return;
        }

        if (newPassword.length() < 8) {
            request.setAttribute("errorMessage", "Lozinka mora imati najmanje 8 karaktera.");
            request.getRequestDispatcher("/user/complete-profile.jsp").forward(request, response);
            return;
        }

        try {
            boolean updated = userService.completeOnboarding(user.getId(), newPassword);
            if (!updated) {
                request.setAttribute("errorMessage", "Promena lozinke nije uspela. Pokušaj ponovo.");
                request.getRequestDispatcher("/user/complete-profile.jsp").forward(request, response);
                return;
            }
        } catch (SQLException ex) {
            throw new ServletException("Greška pri kompletiranju onboardinga.", ex);
        }

        user.setMustChangePassword(false);
        session.setAttribute(SessionKeys.CURRENT_USER, user);

        String redirectTarget = user.getRole().isAdminAreaRole()
                ? "/admin/dashboard.xhtml"
                : "/user/home.jsp";
        response.sendRedirect(request.getContextPath() + redirectTarget);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
