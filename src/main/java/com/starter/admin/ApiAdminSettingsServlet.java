package com.starter.admin;

import com.starter.api.BaseApiServlet;
import com.starter.setting.AppSettingService;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * GET /api/admin/settings — read all settings
 * PUT /api/admin/settings — update settings (partial: only keys present in body are written)
 */
@WebServlet(name = "ApiAdminSettingsServlet", urlPatterns = "/api/admin/settings")
public class ApiAdminSettingsServlet extends BaseApiServlet {

    private final AppSettingService settingService = new AppSettingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!requireAdmin(req, res)) return;
        try {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("registrationEnabled",      settingService.isRegistrationEnabled());
            data.put("emailVerificationEnabled",  settingService.isEmailVerificationEnabled());
            ok(res, data);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!requireAdmin(req, res)) return;

        SettingsRequest body;
        try {
            body = parseBody(req, SettingsRequest.class);
        } catch (Exception ex) {
            error(res, 400, "Invalid request body.");
            return;
        }

        try {
            if (body.registrationEnabled != null) {
                settingService.setRegistrationEnabled(body.registrationEnabled);
            }
            if (body.emailVerificationEnabled != null) {
                settingService.setEmailVerificationEnabled(body.emailVerificationEnabled);
            }

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("registrationEnabled",      settingService.isRegistrationEnabled());
            data.put("emailVerificationEnabled",  settingService.isEmailVerificationEnabled());
            ok(res, data);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    public static class SettingsRequest {
        public Boolean registrationEnabled;
        public Boolean emailVerificationEnabled;
    }
}
