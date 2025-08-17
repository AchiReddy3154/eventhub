package com.example.util;

import com.example.dao.UserDAO;
import com.example.dao.EventDAO;
import com.example.model.User;
import com.example.model.Event;
import com.example.db.DBConnection;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.Date;
import java.time.LocalDate;

/** Utility main to wipe tables and insert dummy data. Run manually: mvn -q -Dexec.mainClass=com.example.util.SeedData exec:java */
public class SeedData {
    public static void main(String[] args) throws Exception {
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement()) {
            System.out.println("[Seed] Truncating tables...");
            st.executeUpdate("SET FOREIGN_KEY_CHECKS=0");
            st.executeUpdate("TRUNCATE registrations");
            st.executeUpdate("TRUNCATE events");
            st.executeUpdate("TRUNCATE users");
            st.executeUpdate("SET FOREIGN_KEY_CHECKS=1");
        }
        UserDAO userDAO = new UserDAO();
        EventDAO eventDAO = new EventDAO();
        // Create admin
        User admin = new User();
        admin.setName("Admin User");
        admin.setEmail("admin@example.com");
        admin.setPassword("admin123");
        admin.setRole("admin");
        userDAO.create(admin);
        // Create student
        User student = new User();
        student.setName("Student One");
        student.setEmail("student1@example.com");
        student.setPassword("student123");
        student.setRole("student");
        userDAO.create(student);
        // Sample events
        for (int i=1;i<=3;i++) {
            Event e = new Event();
            e.setTitle("Sample Event " + i);
            e.setDescription("Description for event " + i);
            e.setLocation("Room " + (100+i));
            e.setDate(Date.valueOf(LocalDate.now().plusDays(i)));
            eventDAO.create(e);
        }
        System.out.println("[Seed] Done. Admin: admin@example.com / admin123  Student: student1@example.com / student123");
    }
}
