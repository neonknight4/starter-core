package com.starter.auth;

import com.starter.user.User;
import com.starter.user.UserService;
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

@WebServlet(name = "CompleteProfileServlet", urlPatterns = "/complete-profile")
public class CompleteProfileServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(SessionKeys.CURRENT_USER);
        if (user == null) {
            response.sendRedirect(LocaleUtil.appendLanguage(request.getContextPath() + "/login", request));
            return;
        }
        String displayName = user.getFullName() != null ? user.getFullName()
                : LocaleUtil.message(request, "common.user.fallback");
        request.setAttribute("displayName", displayName);
        request.getRequestDispatcher("/user/complete-profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(SessionKeys.CURRENT_USER);

        if (user == null) {
            response.sendRedirect(LocaleUtil.appendLanguage(request.getContextPath() + "/login", request));
            return;
        }

        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (isBlank(newPassword) || isBlank(confirmPassword)) {
            request.setAttribute("errorMessage", LocaleUtil.message(request, "onboarding.error.blank"));
            request.getRequestDispatcher("/user/complete-profile.jsp").forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("errorMessage", LocaleUtil.message(request, "onboarding.error.mismatch"));
            request.getRequestDispatcher("/user/complete-profile.jsp").forward(request, response);
            return;
        }

        if (newPassword.length() < 8) {
            request.setAttribute("errorMessage", LocaleUtil.message(request, "onboarding.error.short"));
            request.getRequestDispatcher("/user/complete-profile.jsp").forward(request, response);
            return;
        }

        try {
            boolean updated = userService.completeOnboarding(user.getId(), newPassword);
            if (!updated) {
                request.setAttribute("errorMessage", LocaleUtil.message(request, "onboarding.error.update_failed"));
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
                : "/user/home";
        response.sendRedirect(LocaleUtil.appendLanguage(request.getContextPath() + redirectTarget, request));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
