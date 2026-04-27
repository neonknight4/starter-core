package com.starter.model;

import java.io.Serializable;

public class UserFilter implements Serializable {

    private String searchTerm;
    private String role;
    private String status;

    public String getSearchTerm() { return searchTerm; }
    public void setSearchTerm(String searchTerm) { this.searchTerm = searchTerm; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isEmpty() {
        return (searchTerm == null || searchTerm.isBlank())
                && (role == null || role.isBlank())
                && (status == null || status.isBlank());
    }
}
