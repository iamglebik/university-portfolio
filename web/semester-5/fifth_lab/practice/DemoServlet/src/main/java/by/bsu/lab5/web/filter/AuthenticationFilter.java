package by.bsu.lab5.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

public class AuthenticationFilter implements Filter {

    private static final Set<String> PUBLIC = Set.of(
            "/login", "/register", "/home", "/error", "/logout"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getPathInfo();
        if (path == null) {
            path = "/";
        }

        HttpSession session = req.getSession(false);
        boolean logged = session != null && session.getAttribute("user") != null;

        if (logged || PUBLIC.contains(path)) {
            chain.doFilter(request, response);
            return;
        }

        req.getSession(true).setAttribute("redirectAfterLogin", req.getRequestURI());
        resp.sendRedirect(req.getContextPath() + "/app/login");
    }
}