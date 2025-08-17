package com.example.dao;

import com.example.db.DBConnection;

import java.sql.*;
import java.util.HashSet;
import java.util.Set;

public class RegistrationDAO {
    private static final String INSERT_SQL = "INSERT INTO registrations(user_id,event_id) VALUES(?,?)";
    private static final String LIST_EVENT_IDS_SQL = "SELECT event_id FROM registrations WHERE user_id=?";

    public boolean register(int userId, int eventId) throws SQLException {
        try(Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(INSERT_SQL)) {
            ps.setInt(1, userId);
            ps.setInt(2, eventId);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException dup) {
            return false; // already registered
        }
    }

    public Set<Integer> listRegisteredEventIds(int userId) throws SQLException {
        Set<Integer> ids = new HashSet<>();
        try(Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(LIST_EVENT_IDS_SQL)) {
            ps.setInt(1, userId);
            try(ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        }
        return ids;
    }
}
