package com.example.dao;

import com.example.db.DBConnection;
import com.example.model.User;

import java.sql.*;
import java.util.Optional;
import org.mindrot.jbcrypt.BCrypt;

public class UserDAO {
    private static final String FIND_BY_EMAIL = "SELECT user_id,name,email,password,role FROM users WHERE email=?";
    private static final String INSERT = "INSERT INTO users(name,email,password,role) VALUES(?,?,?,?)";

    public Optional<User> findByEmail(String email) throws SQLException {
        try(Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(FIND_BY_EMAIL)) {
            ps.setString(1, email);
            try(ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = map(rs);
                    return Optional.of(u);
                }
            }
        }
        return Optional.empty();
    }

    public int create(User u) throws SQLException {
        try(Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getName());
            ps.setString(2, u.getEmail());
            String hashed = BCrypt.hashpw(u.getPassword(), BCrypt.gensalt(10));
            ps.setString(3, hashed);
            ps.setString(4, u.getRole() == null ? "student" : u.getRole());
            ps.executeUpdate();
            try(ResultSet rs = ps.getGeneratedKeys()) {
                if(rs.next()) {
                    int id = rs.getInt(1);
                    u.setUserId(id);
                    u.setPassword(hashed);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean verifyPassword(User u, String plain) {
        if(u.getPassword() == null) return false;
        return BCrypt.checkpw(plain, u.getPassword());
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setRole(rs.getString("role"));
        return u;
    }
}
