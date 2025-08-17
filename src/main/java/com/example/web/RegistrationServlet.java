package com.example.web;

import com.example.dao.RegistrationDAO;
import com.example.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name="RegistrationServlet", urlPatterns={"/student/register"})
public class RegistrationServlet extends HttpServlet {
    private final RegistrationDAO dao = new RegistrationDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Object uObj = session == null ? null : session.getAttribute("user");
        if(!(uObj instanceof User)) { resp.sendRedirect("../index.jsp"); return; }
        User user = (User) uObj;
        String eventIdParam = req.getParameter("eventId");
        try {
            int eventId = Integer.parseInt(eventIdParam);
            boolean created = dao.register(user.getUserId(), eventId);
            resp.sendRedirect(req.getContextPath()+"/student/dashboard.jsp?" + (created?"registered=1":"already=1"));
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath()+"/student/dashboard.jsp?error=1");
        }
    }
}
