package com.starter.audit;

import com.starter.api.BaseApiServlet;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "ApiAuditLogServlet", urlPatterns = "/api/admin/audit-log")
public class ApiAuditLogServlet extends BaseApiServlet {

    private static final int DEFAULT_PAGE_SIZE = 25;
    private static final int MAX_PAGE_SIZE = 100;

    private final AuditLogService auditLogService = new AuditLogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!requireAdmin(req, res)) return;
        try {
            int page = Math.max(0, intParam(req, "page", 0));
            int size = Math.max(1, Math.min(intParam(req, "size", DEFAULT_PAGE_SIZE), MAX_PAGE_SIZE));
            int offset = page * size;
            String eventType = resolveEventType(req.getParameter("eventType"));

            List<AuditLogEntry> items = auditLogService.findPage(offset, size, eventType)
                    .stream().map(AuditLogEntry::from).collect(Collectors.toList());
            int total = auditLogService.count(eventType);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("items", items);
            data.put("total", total);
            data.put("page", page);
            data.put("pageSize", size);
            ok(res, data);
        } catch (SQLException ex) {
            error(res, 500, "Internal server error.");
        }
    }

    private String resolveEventType(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try { AuditEvent.valueOf(raw.toUpperCase()); return raw.toUpperCase(); } catch (IllegalArgumentException ex) { return null; }
    }

    private int intParam(HttpServletRequest req, String name, int defaultValue) {
        try { return Integer.parseInt(req.getParameter(name)); } catch (Exception ex) { return defaultValue; }
    }

    public static class AuditLogEntry {
        public Long id;
        public String eventType;
        public Long actorId;
        public String actorEmail;
        public Long targetUserId;
        public String targetEmail;
        public String ipAddress;
        public String details;
        public Long createdAt;

        public static AuditLogEntry from(AuditLog log) {
            AuditLogEntry e = new AuditLogEntry();
            e.id           = log.getId();
            e.eventType    = log.getEventType() == null ? null : log.getEventType().name();
            e.actorId      = log.getActorId();
            e.actorEmail   = log.getActorEmail();
            e.targetUserId = log.getTargetUserId();
            e.targetEmail  = log.getTargetEmail();
            e.ipAddress    = log.getIpAddress();
            e.details      = log.getDetails();
            e.createdAt    = log.getCreatedAt() == null ? null : log.getCreatedAt().getTime();
            return e;
        }
    }
}
