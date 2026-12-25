package by.bsu.lab5.web.filter;

import by.bsu.devteam.entity.Role;
import by.bsu.devteam.entity.User;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

public class AuthorizationFilter implements Filter {

    private static final Logger securityLog = LoggerFactory.getLogger("SECURITY");

    private static final Map<String, Role> REQUIRED = Map.ofEntries(
            Map.entry("/developers", Role.GUEST),
            Map.entry("/projects", Role.GUEST),
            Map.entry("/project-devs", Role.GUEST),
            Map.entry("/invoices", Role.GUEST),
            Map.entry("/assign", Role.ADMIN),
            Map.entry("/free-dev", Role.ADMIN),
            Map.entry("/create-invoice", Role.ADMIN),
            Map.entry("/pay-invoice", Role.ADMIN)
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getPathInfo();
        Role need = path != null ? REQUIRED.get(path) : null;

        if (need == null) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;

        if (user != null && user.getRole().ordinal() >= need.ordinal()) {
            chain.doFilter(request, response);
            return;
        }

        securityLog.warn("ACCESS_DENIED login={} role={} uri={} ip={}",
                user != null ? user.getLogin() : "-",
                user != null ? user.getRole() : "-",
                req.getRequestURI(),
                req.getRemoteAddr());

        resp.sendError(HttpServletResponse.SC_FORBIDDEN);
    }
}