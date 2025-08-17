package com.example.web;

import com.example.dao.EventDAO;
import com.example.model.Event;
import com.example.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

@WebServlet(name="EventServlet", urlPatterns={"/admin/events","/events"})
public class EventServlet extends HttpServlet {
    private final EventDAO dao = new EventDAO();

    private boolean isAdmin(HttpSession session){
        Object u = session == null ? null : session.getAttribute("user");
        return (u instanceof User) && "admin".equalsIgnoreCase(((User)u).getRole());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if(!isAdmin(session)) { resp.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        try {
            List<Event> events = dao.listAll();
            req.setAttribute("events", events);
            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if(!isAdmin(session)) { resp.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        String title = req.getParameter("title");
        String description = req.getParameter("description");
        String dateStr = req.getParameter("date");
        String location = req.getParameter("location");
        try {
            Event e = new Event();
            e.setTitle(title);
            e.setDescription(description);
            e.setLocation(location);
            Date date = Date.valueOf(LocalDate.parse(dateStr));
            e.setDate(date);
            dao.create(e);
            resp.sendRedirect(req.getContextPath() + "/admin/events");
        } catch (Exception ex) {
            throw new ServletException(ex);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if(!isAdmin(session)) { resp.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        String idParam = req.getParameter("id");
        resp.setContentType("application/json");
        try(PrintWriter out = resp.getWriter()) {
            try {
                int id = Integer.parseInt(idParam);
                boolean ok = dao.delete(id);
                out.print("{\"deleted\":" + ok + "}");
            } catch (Exception e) {
                resp.setStatus(400);
                out.print("{\"error\":\""+ e.getMessage().replace("\"","'") +"\"}");
            }
        }
    }
}
