package by.bsu.lab5.web;

import by.bsu.devteam.dao.UserDao;
import by.bsu.devteam.entity.User;
import by.bsu.devteam.security.PasswordUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class LoginCommand implements Command {

    private static final Logger securityLog = LoggerFactory.getLogger("SECURITY");
    private final UserDao userDao = new UserDao();

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String login = req.getParameter("login");
            String password = req.getParameter("password");

            Optional<User> userOpt = userDao.findByLogin(login);

            if (userOpt.isPresent() && PasswordUtil.matches(password, userOpt.get().getPasswordHash())) {
                User user = userOpt.get();
                HttpSession session = req.getSession(true);
                session.setAttribute("user", user);
                securityLog.info("LOGIN_SUCCESS login={} role={} ip={}",
                        user.getLogin(), user.getRole(), req.getRemoteAddr());

                String redirectAfter = (String) session.getAttribute("redirectAfterLogin");
                if (redirectAfter != null && !redirectAfter.isBlank()) {
                    session.removeAttribute("redirectAfterLogin");
                    return "redirect:" + redirectAfter;
                }
                return "redirect:" + req.getContextPath() + "/app/home";
            } else {
                securityLog.warn("LOGIN_FAILED login={} ip={}",
                        login != null ? login : "-", req.getRemoteAddr());
                req.setAttribute("error", "Неверный логин или пароль");
                return "login";
            }
        }
        return "login";
    }
}