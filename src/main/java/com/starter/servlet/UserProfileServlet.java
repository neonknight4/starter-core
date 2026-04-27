package com.starter.servlet;

import com.starter.model.User;
import com.starter.service.UserService;
import com.starter.util.LocaleUtil;
import com.starter.util.PasswordUtil;
import com.starter.util.SessionKeys;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "UserProfileServlet", urlPatterns = "/update-profile")
public class UserProfileServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(SessionKeys.CURRENT_USER);

        if (user == null) {
            response.sendRedirect(LocaleUtil.appendLanguage(request.getContextPath() + "/login.jsp", request));
            return;
        }

        String action = request.getParameter("action");
        String ctx = request.getContextPath();

        if ("email".equals(action)) {
            handleEmailUpdate(request, response, user, ctx);
        } else if ("password".equals(action)) {
            handlePasswordUpdate(request, response, user, ctx);
        } else if ("fullname".equals(action)) {
            handleFullNameUpdate(request, response, user, ctx);
        } else {
            response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile.jsp", request));
        }
    }

    private void handleEmailUpdate(HttpServletRequest request, HttpServletResponse response,
            User user, String ctx) throws ServletException, IOException {
        String newEmail = request.getParameter("email");

        if (isBlank(newEmail)) {
            response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile.jsp?section=email&msg=blank", request));
            return;
        }

        try {
            String error = userService.updateEmail(user.getId(), newEmail);
            if ("taken".equals(error)) {
                response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile.jsp?section=email&msg=taken", request));
                return;
            }
        } catch (SQLException ex) {
            throw new ServletException("Email update failed.", ex);
        }

        user.setEmail(newEmail.trim().toLowerCase(Locale.ROOT));
        response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile.jsp?section=email&msg=changed", request));
    }

    private void handlePasswordUpdate(HttpServletRequest request, HttpServletResponse response,
            User user, String ctx) throws ServletException, IOException {
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (isBlank(currentPassword) || isBlank(newPassword) || isBlank(confirmPassword)) {
            response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile.jsp?section=password&msg=blank", request));
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile.jsp?section=password&msg=mismatch", request));
            return;
        }

        if (newPassword.length() < 8) {
            response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile.jsp?section=password&msg=short", request));
            return;
        }

        try {
            boolean updated = userService.updatePassword(user.getId(), currentPassword, user.getPasswordHash(), newPassword);
            if (!updated) {
                response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile.jsp?section=password&msg=wrong_pass", request));
                return;
            }
        } catch (SQLException ex) {
            throw new ServletException("Password update failed.", ex);
        }

        user.setPasswordHash(PasswordUtil.sha256(newPassword));
        response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile.jsp?section=password&msg=pass_changed", request));
    }

    private void handleFullNameUpdate(HttpServletRequest request, HttpServletResponse response,
            User user, String ctx) throws ServletException, IOException {
        String fullName = request.getParameter("fullName");

        if (isBlank(fullName)) {
            response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile.jsp?section=fullname&msg=blank", request));
            return;
        }

        try {
            userService.updateFullName(user.getId(), fullName);
        } catch (SQLException ex) {
            throw new ServletException("Full name update failed.", ex);
        }

        user.setFullName(fullName.trim());
        response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile.jsp?section=fullname&msg=fn_changed", request));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
