package com.starter.dao;

import com.starter.model.AuditEvent;
import com.starter.model.AuditLog;
import com.starter.util.DatabaseProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AuditLogDao {

    public void insert(AuditLog log) throws SQLException {
        String sql = "INSERT INTO app_audit_log (event_type, actor_id, target_user_id, ip_address, details) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DatabaseProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, log.getEventType().name());
            if (log.getActorId() != null) ps.setLong(2, log.getActorId()); else ps.setNull(2, Types.BIGINT);
            if (log.getTargetUserId() != null) ps.setLong(3, log.getTargetUserId()); else ps.setNull(3, Types.BIGINT);
            ps.setString(4, log.getIpAddress());
            ps.setString(5, log.getDetails());
            ps.executeUpdate();
        }
    }

    public List<AuditLog> findPage(int offset, int limit) throws SQLException {
        String sql = """
            SELECT l.id, l.event_type, l.actor_id, l.target_user_id, l.ip_address, l.details, l.created_at,
                   a.email AS actor_email, t.email AS target_email
            FROM app_audit_log l
            LEFT JOIN app_user a ON l.actor_id = a.id
            LEFT JOIN app_user t ON l.target_user_id = t.id
            ORDER BY l.created_at DESC
            LIMIT ? OFFSET ?
            """;
        List<AuditLog> result = new ArrayList<>();
        try (Connection con = DatabaseProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM app_audit_log";
        try (Connection con = DatabaseProvider.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private AuditLog map(ResultSet rs) throws SQLException {
        AuditLog log = new AuditLog();
        log.setId(rs.getLong("id"));
        log.setEventType(AuditEvent.valueOf(rs.getString("event_type")));
        long actorId = rs.getLong("actor_id");
        if (!rs.wasNull()) log.setActorId(actorId);
        long targetUserId = rs.getLong("target_user_id");
        if (!rs.wasNull()) log.setTargetUserId(targetUserId);
        log.setIpAddress(rs.getString("ip_address"));
        log.setDetails(rs.getString("details"));
        log.setCreatedAt(rs.getTimestamp("created_at"));
        log.setActorEmail(rs.getString("actor_email"));
        log.setTargetEmail(rs.getString("target_email"));
        return log;
    }
}
