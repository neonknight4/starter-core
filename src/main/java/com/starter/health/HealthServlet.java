package com.starter.health;

import com.starter.util.DatabaseProvider;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "HealthServlet", urlPatterns = "/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");

        boolean dbUp = checkDb();
        res.setStatus(dbUp ? 200 : 503);
        res.getWriter().write(String.format(
                "{\"status\":\"%s\",\"db\":\"%s\",\"timestamp\":%d}",
                dbUp ? "UP" : "DOWN",
                dbUp ? "UP" : "DOWN",
                System.currentTimeMillis()
        ));
    }

    private boolean checkDb() {
        try (Connection conn = DatabaseProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1")) {
            ps.execute();
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
