package com.itsinbox.starter.servlet;

import com.itsinbox.starter.dao.UserAvatarDao;
import com.itsinbox.starter.model.UserAvatar;
import com.itsinbox.starter.util.UploadConfig;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "AvatarServlet", urlPatterns = "/avatar/*")
public class AvatarServlet extends HttpServlet {

    private final UserAvatarDao avatarDao = new UserAvatarDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Long userId;
        try {
            userId = Long.parseLong(pathInfo.substring(1));
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        UserAvatar avatar;
        try {
            avatar = avatarDao.findByUserId(userId);
        } catch (SQLException ex) {
            throw new ServletException("Avatar lookup failed.", ex);
        }

        if (avatar == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Path filePath = Path.of(UploadConfig.getUploadDir(), avatar.getFilePath());
        if (!Files.exists(filePath)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.setContentType(avatar.getMimeType());
        response.setContentLengthLong(Files.size(filePath));
        response.setHeader("Cache-Control", "private, max-age=300");

        try (OutputStream out = response.getOutputStream()) {
            Files.copy(filePath, out);
        }
    }
}
