package com.starter.audit;

import java.sql.SQLException;
import java.util.List;

public class AuditLogService {

    private final AuditLogDao dao = new AuditLogDao();

    public void log(AuditEvent event, Long actorId, Long targetUserId, String ip, String details) {
        try {
            AuditLog entry = new AuditLog();
            entry.setEventType(event);
            entry.setActorId(actorId);
            entry.setTargetUserId(targetUserId);
            entry.setIpAddress(ip);
            entry.setDetails(details);
            dao.insert(entry);
        } catch (SQLException ex) {
            System.err.println("[AUDIT] Failed to log event " + event + ": " + ex.getMessage());
        }
    }

    public List<AuditLog> findPage(int offset, int limit) throws SQLException {
        return dao.findPage(offset, limit);
    }

    public List<AuditLog> findPage(int offset, int limit, String eventType) throws SQLException {
        return dao.findPage(offset, limit, eventType);
    }

    public int count() throws SQLException {
        return dao.count();
    }

    public int count(String eventType) throws SQLException {
        return dao.count(eventType);
    }
}
