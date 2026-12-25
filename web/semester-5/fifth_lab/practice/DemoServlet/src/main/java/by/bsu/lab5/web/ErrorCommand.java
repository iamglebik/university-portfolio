package by.bsu.lab5.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ErrorCommand implements Command {

    private static final Logger securityLog = LoggerFactory.getLogger("SECURITY");

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        Object codeObj = req.getAttribute("jakarta.servlet.error.status_code");
        Object msgObj = req.getAttribute("jakarta.servlet.error.message");
        Object excObj = req.getAttribute("jakarta.servlet.error.exception");

        int status = 500;
        if (codeObj instanceof Integer i) {
            status = i;
        }

        String message;
        switch (status) {
            case 400 -> message = "Некорректный запрос. Проверьте введённые данные.";
            case 403 -> message = "У вас недостаточно прав для доступа к этому разделу.";
            case 404 -> message = "Запрашиваемая страница или команда не найдена.";
            case 405 -> message = "Метод запроса не поддерживается.";
            case 500 -> message = "На сервере произошла непредвиденная ошибка.";
            default -> message = msgObj != null ? msgObj.toString() : "Неизвестная ошибка.";
        }

        if (status >= 500 && excObj instanceof Throwable t) {
            securityLog.error("PAGE_EXCEPTION uri={} status={}",
                    req.getAttribute("jakarta.servlet.error.request_uri"), status, t);
        } else if (status == 403 || status == 404) {
            securityLog.warn("PAGE_ERROR uri={} status={}",
                    req.getAttribute("jakarta.servlet.error.request_uri"), status);
        }

        req.setAttribute("status", status);
        req.setAttribute("message", message);
        return "error";
    }
}