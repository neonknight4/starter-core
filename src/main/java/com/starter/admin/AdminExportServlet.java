package com.starter.admin;

import com.starter.user.User;
import com.starter.user.UserFilter;
import com.starter.user.UserService;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "AdminExportServlet", urlPatterns = "/admin/export/users")
public class AdminExportServlet extends HttpServlet {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        UserFilter filter = new UserFilter();
        filter.setSearchTerm(req.getParameter("search"));
        filter.setRole(req.getParameter("role"));
        filter.setStatus(req.getParameter("status"));

        List<User> users;
        try {
            users = userService.findFiltered(filter);
        } catch (SQLException ex) {
            res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        res.setContentType("text/csv; charset=UTF-8");
        res.setHeader("Content-Disposition", "attachment; filename=\"users.csv\"");

        PrintWriter out = res.getWriter();
        out.write('﻿'); // UTF-8 BOM for Excel
        out.println("ID,Email,Full Name,Role,Active,Created At");
        for (User u : users) {
            out.println(
                    u.getId() + ","
                    + csv(u.getEmail()) + ","
                    + csv(u.getFullName()) + ","
                    + csv(u.getRole() != null ? u.getRole().name() : "") + ","
                    + (u.isActive() ? "1" : "0") + ","
                    + (u.getCreatedAt() != null
                    ? u.getCreatedAt().toLocalDateTime().format(DATE_FMT)
                    : "")
            );
        }
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
