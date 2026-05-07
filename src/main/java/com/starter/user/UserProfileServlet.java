package com.starter.user;

import com.starter.audit.AuditEvent;
import com.starter.audit.AuditLogService;
import com.starter.user.avatar.UserAvatarDao;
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

@WebServlet(name = "UserProfileServlet", urlPatterns = {"/update-profile", "/user/profile"})
public class UserProfileServlet extends HttpServlet {

    private final UserService userService = new UserService();
    private final UserAvatarDao avatarDao = new UserAvatarDao();
    private final AuditLogService auditService = new AuditLogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(SessionKeys.CURRENT_USER);
        if (user == null) {
            response.sendRedirect(LocaleUtil.appendLanguage(request.getContextPath() + "/login", request));
            return;
        }

        request.setAttribute("userInitials", UserService.getInitials(user));
        request.setAttribute("userId", user.getId());
        request.setAttribute("userFullName", user.getFullName());
        request.setAttribute("userEmail", user.getEmail());

        boolean hasAvatar = false;
        try { hasAvatar = avatarDao.findByUserId(user.getId()) != null; } catch (Exception ignored) {}
        request.setAttribute("hasAvatar", hasAvatar);

        resolveFlashMessage(request, request.getParameter("section"), request.getParameter("msg"));

        request.getRequestDispatcher("/user/profile.jsp").forward(request, response);
    }

    private void resolveFlashMessage(HttpServletRequest request, String section, String msg) {
        if (msg == null) return;
        switch (msg) {
            case "changed":
                request.setAttribute("emailMsg", LocaleUtil.message(request, "profile.email.changed"));
                request.setAttribute("emailSuccess", Boolean.TRUE); break;
            case "taken":
                request.setAttribute("emailMsg", LocaleUtil.message(request, "profile.email.taken")); break;
            case "pass_changed":
                request.setAttribute("passwordMsg", LocaleUtil.message(request, "profile.password.changed"));
                request.setAttribute("passwordSuccess", Boolean.TRUE); break;
            case "wrong_pass":
                request.setAttribute("passwordMsg", LocaleUtil.message(request, "profile.password.wrong_current")); break;
            case "mismatch":
                request.setAttribute("passwordMsg", LocaleUtil.message(request, "profile.password.mismatch")); break;
            case "short":
                request.setAttribute("passwordMsg", LocaleUtil.message(request, "profile.password.short")); break;
            case "avatar_saved":
                request.setAttribute("avatarMsg", LocaleUtil.message(request, "profile.avatar.saved"));
                request.setAttribute("avatarSuccess", Boolean.TRUE); break;
            case "avatar_too_large":
                request.setAttribute("avatarMsg", LocaleUtil.message(request, "profile.avatar.too_large")); break;
            case "avatar_bad_type":
                request.setAttribute("avatarMsg", LocaleUtil.message(request, "profile.avatar.bad_type")); break;
            case "avatar_empty":
                request.setAttribute("avatarMsg", LocaleUtil.message(request, "profile.avatar.empty")); break;
            case "fn_changed":
                request.setAttribute("fullnameMsg", LocaleUtil.message(request, "profile.fullname.changed"));
                request.setAttribute("fullnameSuccess", Boolean.TRUE); break;
            case "blank":
                if ("email".equals(section)) request.setAttribute("emailMsg", LocaleUtil.message(request, "profile.email.blank"));
                else if ("fullname".equals(section)) request.setAttribute("fullnameMsg", LocaleUtil.message(request, "profile.fullname.blank"));
                else request.setAttribute("passwordMsg", LocaleUtil.message(request, "profile.password.blank"));
                break;
            default:
                if ("email".equals(section)) request.setAttribute("emailMsg", LocaleUtil.message(request, "common.error.retry"));
                else if ("password".equals(section)) request.setAttribute("passwordMsg", LocaleUtil.message(request, "common.error.retry"));
                else if ("fullname".equals(section)) request.setAttribute("fullnameMsg", LocaleUtil.message(request, "common.error.retry"));
                else request.setAttribute("avatarMsg", LocaleUtil.message(request, "common.error.retry"));
        }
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

        String action = request.getParameter("action");
        String ctx = request.getContextPath();

        if ("email".equals(action)) {
            handleEmailUpdate(request, response, user, ctx);
        } else if ("password".equals(action)) {
            handlePasswordUpdate(request, response, user, ctx);
        } else if ("fullname".equals(action)) {
            handleFullNameUpdate(request, response, user, ctx);
        } else {
            response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile", request));
        }
    }

    private void handleEmailUpdate(HttpServletRequest request, HttpServletResponse response,
            User user, String ctx) throws ServletException, IOException {
        String newEmail = request.getParameter("email");

        if (isBlank(newEmail)) {
            response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile?section=email&msg=blank", request));
            return;
        }

        try {
            String error = userService.updateEmail(user.getId(), newEmail);
            if ("taken".equals(error)) {
                response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile?section=email&msg=taken", request));
                return;
            }
        } catch (SQLException ex) {
            throw new ServletException("Email update failed.", ex);
        }

        user.setEmail(newEmail.trim().toLowerCase(Locale.ROOT));
        auditService.log(AuditEvent.EMAIL_CHANGED, user.getId(), user.getId(), request.getRemoteAddr(), null);
        response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile?section=email&msg=changed", request));
    }

    private void handlePasswordUpdate(HttpServletRequest request, HttpServletResponse response,
            User user, String ctx) throws ServletException, IOException {
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (isBlank(currentPassword) || isBlank(newPassword) || isBlank(confirmPassword)) {
            response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile?section=password&msg=blank", request));
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile?section=password&msg=mismatch", request));
            return;
        }

        if (newPassword.length() < 8) {
            response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile?section=password&msg=short", request));
            return;
        }

        try {
            boolean updated = userService.updatePassword(user.getId(), currentPassword, user.getPasswordHash(), newPassword);
            if (!updated) {
                response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile?section=password&msg=wrong_pass", request));
                return;
            }
        } catch (SQLException ex) {
            throw new ServletException("Password update failed.", ex);
        }

        user.setPasswordHash(PasswordUtil.hash(newPassword));
        auditService.log(AuditEvent.PASSWORD_CHANGED, user.getId(), user.getId(), request.getRemoteAddr(), null);
        response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile?section=password&msg=pass_changed", request));
    }

    private void handleFullNameUpdate(HttpServletRequest request, HttpServletResponse response,
            User user, String ctx) throws ServletException, IOException {
        String fullName = request.getParameter("fullName");

        if (isBlank(fullName)) {
            response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile?section=fullname&msg=blank", request));
            return;
        }

        try {
            userService.updateFullName(user.getId(), fullName);
        } catch (SQLException ex) {
            throw new ServletException("Full name update failed.", ex);
        }

        user.setFullName(fullName.trim());
        auditService.log(AuditEvent.NAME_CHANGED, user.getId(), user.getId(), request.getRemoteAddr(), null);
        response.sendRedirect(LocaleUtil.appendLanguage(ctx + "/user/profile?section=fullname&msg=fn_changed", request));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
