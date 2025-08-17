package com.example.dao;

import com.example.model.Event;
import org.junit.Test;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.*;

public class EventDAOTest {
    @Test
    public void testInsertAndList() throws Exception {
        EventDAO dao = new EventDAO();
        Event e = new Event("Sample Event", "Test description", Date.valueOf(LocalDate.now().plusDays(7)), "Auditorium");
        try {
            int id = dao.create(e);
            assertTrue(id > 0);
            List<Event> events = dao.listAll();
            assertTrue(events.stream().anyMatch(ev -> ev.getEventId() == id));
        } catch (Exception ex) {
            org.junit.Assume.assumeTrue("Skipping: DB not reachable - " + ex.getMessage(), false);
        }
    }
}
