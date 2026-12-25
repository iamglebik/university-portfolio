package by.bsu.lab5.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@WebFilter(urlPatterns = "/app/*")
public class VisitFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String lastVisit = "первый визит";
        int count = 0;

        if (req.getCookies() != null) {
            for (Cookie c : req.getCookies()) {
                if ("lastVisit".equals(c.getName())) lastVisit = c.getValue();
                if ("visitCount".equals(c.getName())) {
                    try { count = Integer.parseInt(c.getValue()); } catch (NumberFormatException ignored) {}
                }
            }
        }

        String now = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy_HH:mm:ss"));

        Cookie last = new Cookie("lastVisit", now);
        last.setMaxAge(60 * 60 * 24 * 365);
        last.setPath(req.getContextPath());
        resp.addCookie(last);

        Cookie cnt = new Cookie("visitCount", String.valueOf(count + 1));
        cnt.setMaxAge(60 * 60 * 24 * 365);
        cnt.setPath(req.getContextPath());
        resp.addCookie(cnt);

        req.setAttribute("lastVisit", lastVisit);
        req.setAttribute("visitCount", count + 1);

        chain.doFilter(request, response);
    }
}