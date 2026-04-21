package com.itsinbox.starter.service;

import com.itsinbox.starter.dao.UserAvatarDao;
import com.itsinbox.starter.model.UserAvatar;
import com.itsinbox.starter.util.UploadConfig;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;

public class UserAvatarService {

    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024; // 2 MB

    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/gif", ".gif",
            "image/webp", ".webp"
    );

    private final UserAvatarDao avatarDao = new UserAvatarDao();

    public UserAvatar findByUserId(Long userId) throws SQLException {
        return avatarDao.findByUserId(userId);
    }

    /**
     * Returns null on success, error message on failure.
     */
    public String save(Long userId, Part filePart) throws IOException, SQLException {
        if (filePart == null || filePart.getSize() == 0) {
            return "Nije odabran fajl.";
        }
        if (filePart.getSize() > MAX_FILE_SIZE) {
            return "Fajl je preveliki (max 2 MB).";
        }

        String contentType = filePart.getContentType();
        String ext = ALLOWED_TYPES.get(contentType == null ? "" : contentType.toLowerCase());
        if (ext == null) {
            return "Format nije podržan (JPEG, PNG, GIF, WEBP).";
        }

        UserAvatar existing = avatarDao.findByUserId(userId);

        String filename = userId + "_" + UUID.randomUUID().toString().replace("-", "") + ext;
        Path uploadDir = Path.of(UploadConfig.getUploadDir());
        Files.createDirectories(uploadDir);

        try (InputStream in = filePart.getInputStream()) {
            Files.copy(in, uploadDir.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        }

        if (existing != null) {
            Path oldFile = uploadDir.resolve(existing.getFilePath());
            Files.deleteIfExists(oldFile);
        }

        UserAvatar avatar = new UserAvatar();
        avatar.setUserId(userId);
        avatar.setFilePath(filename);
        avatar.setOriginalName(extractFilename(filePart));
        avatar.setMimeType(contentType);
        avatar.setFileSize(filePart.getSize());
        avatarDao.save(avatar);

        return null;
    }

    private String extractFilename(Part part) {
        String cd = part.getHeader("content-disposition");
        if (cd == null) return "avatar";
        for (String token : cd.split(";")) {
            token = token.trim();
            if (token.startsWith("filename")) {
                String name = token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
                int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
                return slash >= 0 ? name.substring(slash + 1) : name;
            }
        }
        return "avatar";
    }
}
