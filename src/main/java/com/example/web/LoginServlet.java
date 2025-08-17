package com.example.web;

import com.example.dao.UserDAO;
import com.example.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Redirect GET /login to the main login page (index.jsp)
        resp.sendRedirect(req.getContextPath() + "/index.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        try {
            Optional<User> uOpt = userDAO.findByEmail(email);
            if(uOpt.isPresent() && new com.example.dao.UserDAO().verifyPassword(uOpt.get(), password)) {
                HttpSession session = req.getSession(true);
                session.setAttribute("user", uOpt.get());
                String ctx = req.getContextPath();
                if("admin".equalsIgnoreCase(uOpt.get().getRole())) {
                    resp.sendRedirect(ctx + "/admin/events");
                } else {
                    resp.sendRedirect(ctx + "/student/dashboard.jsp");
                }
            } else {
                resp.sendRedirect(req.getContextPath()+"/index.jsp?error=1");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
