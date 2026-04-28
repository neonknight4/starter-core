package com.starter.user;

import com.starter.api.BaseApiServlet;
import com.starter.user.avatar.UserAvatarDao;
import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ApiMeServlet", urlPatterns = {"/api/me", "/api/me/*"})
public class ApiMeServlet extends BaseApiServlet {

    private final UserService userService = new UserService();
    private final UserAvatarDao avatarDao = new UserAvatarDao();

    // GET /api/me
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        User user = getAuthUser(req);
        try {
            boolean hasAvatar = avatarDao.findByUserId(user.getId()) != null;
            ok(res, UserResponse.from(user, hasAvatar));
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    // PUT /api/me/fullname | /api/me/email | /api/me/password
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String action = pathAction(req);
        switch (action) {
            case "/fullname" ->
                handleFullName(req, res);
            case "/email" ->
                handleEmail(req, res);
            case "/password" ->
                handlePassword(req, res);
            default ->
                error(res, 404, "Unknown endpoint.");
        }
    }

    private void handleFullName(HttpServletRequest req, HttpServletResponse res) throws IOException {
        User user = getAuthUser(req);
        FullNameRequest body;
        try {
            body = parseBody(req, FullNameRequest.class);
        } catch (Exception ex) {
            error(res, 400, "Invalid body.");
            return;
        }
        if (isBlank(body.fullName)) {
            error(res, 400, "fullName is required.");
            return;
        }
        try {
            userService.updateFullName(user.getId(), body.fullName);
            ok(res);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    private void handleEmail(HttpServletRequest req, HttpServletResponse res) throws IOException {
        User user = getAuthUser(req);
        EmailRequest body;
        try {
            body = parseBody(req, EmailRequest.class);
        } catch (Exception ex) {
            error(res, 400, "Invalid body.");
            return;
        }
        if (isBlank(body.email)) {
            error(res, 400, "email is required.");
            return;
        }
        try {
            String err = userService.updateEmail(user.getId(), body.email);
            if ("taken".equals(err)) {
                error(res, 409, "Email already in use.");
                return;
            }
            ok(res);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    private void handlePassword(HttpServletRequest req, HttpServletResponse res) throws IOException {
        User user = getAuthUser(req);
        PasswordRequest body;
        try {
            body = parseBody(req, PasswordRequest.class);
        } catch (Exception ex) {
            error(res, 400, "Invalid body.");
            return;
        }
        if (isBlank(body.currentPassword) || isBlank(body.newPassword)) {
            error(res, 400, "currentPassword and newPassword are required.");
            return;
        }
        if (body.newPassword.length() < 8) {
            error(res, 422, "Password must be at least 8 characters.");
            return;
        }
        try {
            boolean updated = userService.updatePassword(user.getId(), body.currentPassword, user.getPasswordHash(), body.newPassword);
            if (!updated) {
                error(res, 401, "Current password is incorrect.");
                return;
            }
            ok(res);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    private String pathAction(HttpServletRequest req) {
        String info = req.getPathInfo();
        return info == null ? "" : info;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    public static class FullNameRequest {

        public String fullName;
    }

    public static class EmailRequest {

        public String email;
    }

    public static class PasswordRequest {

        public String currentPassword;
        public String newPassword;
    }
}
