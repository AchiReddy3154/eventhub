package com.example.web;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

/** Simple auth/role filter to protect /admin/* and /student/* paths. */
public class AuthFilter implements Filter {
    @Override
    public void init(FilterConfig filterConfig) {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        String ctx = req.getContextPath();
        String uri = req.getRequestURI();

        if (session == null || session.getAttribute("userRole") == null) {
            resp.sendRedirect(ctx + "/index.jsp?error=login");
            return;
        }
        String role = (String) session.getAttribute("userRole");
        if (uri.startsWith(ctx + "/admin") && !"admin".equals(role)) {
            resp.sendRedirect(ctx + "/index.jsp?error=forbidden");
            return;
        }
        if (uri.startsWith(ctx + "/student") && !"student".equals(role)) {
            resp.sendRedirect(ctx + "/index.jsp?error=forbidden");
            return;
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}
