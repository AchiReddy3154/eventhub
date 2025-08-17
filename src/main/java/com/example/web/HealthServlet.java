package com.example.web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import com.example.db.DBConnection;

/**
 * Simple health/diagnostics endpoint.
 * URL: /health
 * Reports: DB connectivity, counts of users/events, and context info.
 */
@WebServlet(name="HealthServlet", urlPatterns={"/health"})
public class HealthServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.println("OK: Health endpoint reached");
            out.println("contextPath=" + req.getContextPath());
            try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement()) {
                long userCount = count(st, "SELECT COUNT(*) FROM users");
                long eventCount = count(st, "SELECT COUNT(*) FROM events");
                out.println("dbConnection=UP");
                out.println("users=" + userCount);
                out.println("events=" + eventCount);
            } catch (Exception e) {
                out.println("dbConnection=DOWN error=" + e.getClass().getSimpleName() + ":" + e.getMessage());
            }
        }
    }

    private long count(Statement st, String sql) {
        try (ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getLong(1);
        } catch (Exception ignore) {}
        return -1;
    }
}
