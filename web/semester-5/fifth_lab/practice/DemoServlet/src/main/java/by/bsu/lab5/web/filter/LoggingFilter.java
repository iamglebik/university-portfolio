package by.bsu.lab5.web.filter;

import by.bsu.devteam.entity.User;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDateTime;

public class LoggingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpSession session = req.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        String login = user != null ? user.getLogin() : "-";
        log.info("{} {} {} ip={} user={}",
                req.getMethod(),
                req.getRequestURI(),
                LocalDateTime.now(),
                req.getRemoteAddr(),
                login);
        chain.doFilter(request, response);
    }
}