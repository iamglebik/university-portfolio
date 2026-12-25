package by.bsu.lab5.web;

import by.bsu.devteam.dao.UserDao;
import by.bsu.devteam.entity.Role;
import by.bsu.devteam.entity.User;
import by.bsu.devteam.security.PasswordUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;

public class RegisterCommand implements Command {

    private static final Logger securityLog = LoggerFactory.getLogger("SECURITY");
    private final UserDao userDao = new UserDao();

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        if (!"POST".equalsIgnoreCase(req.getMethod())) {
            return "register";
        }

        String login = trim(req.getParameter("login"));
        String password = req.getParameter("password");
        String password2 = req.getParameter("password2");

        if (login == null || login.isBlank() || password == null || password.isBlank()
                || !password.equals(password2)) {
            req.setAttribute("error", "Проверьте правильность заполнения полей");
            return "register";
        }

        if (userDao.existsByLogin(login)) {
            req.setAttribute("error", "Логин уже занят");
            return "register";
        }

        User user = new User(login, PasswordUtil.hash(password), Role.GUEST, LocalDate.now());
        userDao.save(user);

        securityLog.info("REGISTER login={} ip={}", login, req.getRemoteAddr());

        req.setAttribute("message", "Регистрация успешна. Войдите в систему.");
        return "login";
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }
}