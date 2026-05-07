package com.starter.audit;

import com.starter.util.dao.BaseDao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class AuditLogDao extends BaseDao {

    private static final String INSERT_SQL
            = "INSERT INTO app_audit_log (event_type, actor_id, target_user_id, ip_address, details) VALUES (?, ?, ?, ?, ?)";
    private static final String FIND_PAGE_SQL = """
            SELECT l.id, l.event_type, l.actor_id, l.target_user_id, l.ip_address, l.details, l.created_at,
                   a.email AS actor_email, t.email AS target_email
            FROM app_audit_log l
            LEFT JOIN app_user a ON l.actor_id = a.id
            LEFT JOIN app_user t ON l.target_user_id = t.id
            ORDER BY l.created_at DESC
            LIMIT ? OFFSET ?
            """;
    private static final String COUNT_SQL
            = "SELECT COUNT(*) FROM app_audit_log";

    public void insert(AuditLog log) throws SQLException {
        execute(INSERT_SQL,
                log.getEventType().name(),
                log.getActorId(),
                log.getTargetUserId(),
                log.getIpAddress(),
                log.getDetails());
    }

    public List<AuditLog> findPage(int offset, int limit) throws SQLException {
        return queryList(FIND_PAGE_SQL, this::map, limit, offset);
    }

    public List<AuditLog> findPage(int offset, int limit, String eventType) throws SQLException {
        if (eventType == null || eventType.isBlank()) {
            return findPage(offset, limit);
        }
        String sql = """
                SELECT l.id, l.event_type, l.actor_id, l.target_user_id, l.ip_address, l.details, l.created_at,
                       a.email AS actor_email, t.email AS target_email
                FROM app_audit_log l
                LEFT JOIN app_user a ON l.actor_id = a.id
                LEFT JOIN app_user t ON l.target_user_id = t.id
                WHERE l.event_type = ?
                ORDER BY l.created_at DESC
                LIMIT ? OFFSET ?
                """;
        return queryList(sql, this::map, eventType, limit, offset);
    }

    public int count() throws SQLException {
        return queryCount(COUNT_SQL);
    }

    public int count(String eventType) throws SQLException {
        if (eventType == null || eventType.isBlank()) {
            return count();
        }
        return queryCount("SELECT COUNT(*) FROM app_audit_log WHERE event_type = ?", eventType);
    }

    private AuditLog map(ResultSet rs) throws SQLException {
        AuditLog log = new AuditLog();
        log.setId(rs.getLong("id"));
        log.setEventType(AuditEvent.valueOf(rs.getString("event_type")));
        long actorId = rs.getLong("actor_id");
        if (!rs.wasNull()) {
            log.setActorId(actorId);
        }
        long targetUserId = rs.getLong("target_user_id");
        if (!rs.wasNull()) {
            log.setTargetUserId(targetUserId);
        }
        log.setIpAddress(rs.getString("ip_address"));
        log.setDetails(rs.getString("details"));
        log.setCreatedAt(rs.getTimestamp("created_at"));
        log.setActorEmail(rs.getString("actor_email"));
        log.setTargetEmail(rs.getString("target_email"));
        return log;
    }
}
