package com.starter.user.avatar;

import com.starter.api.BaseApiServlet;
import com.starter.audit.AuditEvent;
import com.starter.audit.AuditLogService;
import com.starter.user.User;
import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

@WebServlet(name = "ApiMeAvatarServlet", urlPatterns = "/api/me/avatar")
@MultipartConfig(
        maxFileSize = 2 * 1024 * 1024,
        maxRequestSize = 3 * 1024 * 1024,
        fileSizeThreshold = 512 * 1024
)
public class ApiMeAvatarServlet extends BaseApiServlet {

    private final UserAvatarService avatarService = new UserAvatarService();
    private final UserAvatarDao avatarDao = new UserAvatarDao();
    private final AuditLogService auditLogService = new AuditLogService();

    // POST /api/me/avatar — upload avatar
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        User user = getAuthUser(req);
        Part filePart;
        try {
            filePart = req.getPart("avatar");
        } catch (Exception ex) {
            error(res, 400, "Multipart request expected.");
            return;
        }
        try {
            String err = avatarService.save(user.getId(), filePart);
            if (err != null) {
                error(res, 422, err);
                return;
            }
            auditLogService.log(AuditEvent.AVATAR_UPDATED, user.getId(), null, clientIp(req), "api upload");
            ok(res);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    // DELETE /api/me/avatar — remove avatar
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        User user = getAuthUser(req);
        try {
            avatarDao.deleteByUserId(user.getId());
            auditLogService.log(AuditEvent.AVATAR_UPDATED, user.getId(), null, clientIp(req), "api delete");
            ok(res);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }
}
