package com.example.dao;

import com.example.db.DBConnection;
import com.example.model.Event;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventDAO {
    private static final String INSERT_SQL = "INSERT INTO events(title, description, date, location) VALUES(?,?,?,?)";
    private static final String LIST_SQL = "SELECT event_id, title, description, date, location FROM events ORDER BY date";
    private static final String DELETE_SQL = "DELETE FROM events WHERE event_id=?";
    
    public int create(Event e) throws SQLException {
        try(Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getTitle());
            ps.setString(2, e.getDescription());
            ps.setDate(3, e.getDate());
            ps.setString(4, e.getLocation());
            ps.executeUpdate();
            try(ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    e.setEventId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public List<Event> listAll() throws SQLException {
        List<Event> events = new ArrayList<>();
        try(Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(LIST_SQL); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Event e = new Event();
                e.setEventId(rs.getInt("event_id"));
                e.setTitle(rs.getString("title"));
                e.setDescription(rs.getString("description"));
                e.setDate(rs.getDate("date"));
                e.setLocation(rs.getString("location"));
                events.add(e);
            }
        }
        return events;
    }

    public boolean delete(int eventId) throws SQLException {
        try(Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(DELETE_SQL)) {
            ps.setInt(1, eventId);
            return ps.executeUpdate() > 0;
        }
    }
}
