package by.bsu.lab5.web;

import by.bsu.devteam.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogoutCommand implements Command {

    private static final Logger securityLog = LoggerFactory.getLogger("SECURITY");

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        HttpSession session = req.getSession(false);
        String login = "-";
        if (session != null) {
            Object userObj = session.getAttribute("user");
            if (userObj instanceof User user) {
                login = user.getLogin();
            }
            session.invalidate();
        }
        securityLog.info("LOGOUT login={} ip={}", login, req.getRemoteAddr());
        return "redirect:" + req.getContextPath() + "/app/login";
    }
}