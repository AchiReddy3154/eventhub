package com.example.web;

import com.example.dao.UserDAO;
import com.example.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Forward to registration page JSP
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        try {
            if(userDAO.findByEmail(email).isPresent()) {
                resp.sendRedirect("register.jsp?exists=1");
                return;
            }
            User u = new User();
            u.setName(name);
            u.setEmail(email);
            u.setPassword(password); // hashed in DAO
            u.setRole("student");
            userDAO.create(u);
            resp.sendRedirect("index.jsp?registered=1");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
