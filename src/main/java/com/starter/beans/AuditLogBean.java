package com.starter.beans;

import com.starter.model.AuditLog;
import com.starter.service.AuditLogService;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

@Named
@ViewScoped
public class AuditLogBean implements Serializable {

    private static final int PAGE_SIZE = 25;

    private final AuditLogService auditLogService = new AuditLogService();

    private List<AuditLog> pagedEntries;
    private int currentPage = 1;
    private int totalCount = -1;

    public List<AuditLog> getPagedEntries() {
        if (pagedEntries == null) {
            int offset = (currentPage - 1) * PAGE_SIZE;
            try {
                pagedEntries = auditLogService.findPage(offset, PAGE_SIZE);
            } catch (SQLException ex) {
                pagedEntries = Collections.emptyList();
            }
        }
        return pagedEntries;
    }

    public int getTotalCount() {
        if (totalCount < 0) {
            try {
                totalCount = auditLogService.count();
            } catch (SQLException ex) {
                totalCount = 0;
            }
        }
        return totalCount;
    }

    public int getTotalPages() {
        int total = getTotalCount();
        return total == 0 ? 1 : (int) Math.ceil((double) total / PAGE_SIZE);
    }

    public boolean isFirstPage() { return currentPage <= 1; }
    public boolean isLastPage() { return currentPage >= getTotalPages(); }
    public int getCurrentPage() { return currentPage; }

    public String prevPage() {
        if (!isFirstPage()) {
            currentPage--;
            pagedEntries = null;
        }
        return null;
    }

    public String nextPage() {
        if (!isLastPage()) {
            currentPage++;
            pagedEntries = null;
        }
        return null;
    }

    public String getEventLabel(AuditLog log) {
        if (log == null || log.getEventType() == null) return "";
        return "admin.audit_log.event." + log.getEventType().name();
    }

    public String getEventBadgeClass(AuditLog log) {
        if (log == null || log.getEventType() == null) return "badge";
        return switch (log.getEventType()) {
            case LOGIN_FAILURE -> "badge badge-danger";
            case LOGIN_SUCCESS, LOGOUT -> "badge badge-neutral";
            case USER_CREATED -> "badge badge-success";
            case STATUS_CHANGED, PASSWORD_RESET -> "badge badge-warn";
            default -> "badge";
        };
    }
}
