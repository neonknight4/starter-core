package com.starter.servlet;

import com.starter.model.User;
import com.starter.service.UserAvatarService;
import com.starter.util.LocaleUtil;
import com.starter.util.SessionKeys;
import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

@WebServlet(name = "AvatarUploadServlet", urlPatterns = "/upload-avatar")
@MultipartConfig(
    maxFileSize = 2 * 1024 * 1024,
    maxRequestSize = 3 * 1024 * 1024,
    fileSizeThreshold = 512 * 1024
)
public class AvatarUploadServlet extends HttpServlet {

    private final UserAvatarService avatarService = new UserAvatarService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(SessionKeys.CURRENT_USER);

        if (user == null) {
            response.sendRedirect(LocaleUtil.appendLanguage(request.getContextPath() + "/login.jsp", request));
            return;
        }

        String ctx = request.getContextPath();
        String profileBase = user.getRole() != null && user.getRole().isAdminAreaRole()
                ? ctx + "/admin/profile.xhtml"
                : ctx + "/user/profile.jsp";
        Part filePart = request.getPart("avatar");

        String error;
        try {
            error = avatarService.save(user.getId(), filePart);
        } catch (SQLException ex) {
            throw new ServletException("Avatar save failed.", ex);
        }

        if (error != null) {
            String msgKey = toMsgKey(error);
            response.sendRedirect(LocaleUtil.appendLanguage(profileBase + "?section=avatar&msg=" + msgKey, request));
            return;
        }

        response.sendRedirect(LocaleUtil.appendLanguage(profileBase + "?section=avatar&msg=avatar_saved", request));
    }

    private String toMsgKey(String serviceError) {
        if (serviceError.contains("preveliki")) return "avatar_too_large";
        if (serviceError.contains("Format")) return "avatar_bad_type";
        if (serviceError.contains("odabran")) return "avatar_empty";
        return "error";
    }
}
