package by.bsu.lab5.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "dispatcher", urlPatterns = "/app/*")
public class DispatcherServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(DispatcherServlet.class);
    private static final Logger securityLog = LoggerFactory.getLogger("SECURITY");

    private TemplateEngine engine;
    private JakartaServletWebApplication application;
    private final Map<String, Command> commands = new HashMap<>();

    @Override
    public void init() throws ServletException {
        application = JakartaServletWebApplication.buildApplication(getServletContext());

        WebApplicationTemplateResolver resolver = new WebApplicationTemplateResolver(application);
        resolver.setPrefix("/WEB-INF/templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        resolver.setCacheable(false);

        engine = new TemplateEngine();
        engine.setTemplateResolver(resolver);

        commands.put("developers", new DevelopersCommand());
        commands.put("free-dev", new FreeDeveloperCommand());
        commands.put("projects", new ProjectsCommand());
        commands.put("project-devs", new ProjectDevelopersCommand());
        commands.put("assign", new AssignCommand());
        commands.put("invoices", new InvoicesCommand());
        commands.put("create-invoice", new CreateInvoiceCommand());
        commands.put("pay-invoice", new PayInvoiceCommand());

        commands.put("home", new HomeCommand());
        commands.put("login", new LoginCommand());
        commands.put("logout", new LogoutCommand());
        commands.put("register", new RegisterCommand());
        commands.put("error", new ErrorCommand());

        log.info("Приложение запущено. Зарегистрировано команд: {}", commands.size());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        process(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        process(req, resp);
    }

    private void process(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if (path == null || path.equals("/") || path.equals("/index")) {
            resp.sendRedirect(req.getContextPath() + "/app/home");
            return;
        }

        String key = path.substring(1);
        log.info("Запрос: {} {}", req.getMethod(), req.getRequestURI());

        Command command = commands.get(key);
        if (command == null) {
            securityLog.warn("PAGE_NOT_FOUND uri={}", req.getRequestURI());
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String templateName;
        try {
            templateName = command.execute(req, resp);
        } catch (Exception e) {
            log.error("Ошибка при обработке запроса {}", req.getRequestURI(), e);
            securityLog.error("EXCEPTION uri={}", req.getRequestURI(), e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        if (templateName == null) {
            return;
        }

        if (templateName.startsWith("redirect:")) {
            resp.sendRedirect(templateName.substring("redirect:".length()));
            return;
        }

        var exchange = application.buildExchange(req, resp);
        WebContext ctx = new WebContext(exchange, req.getLocale());

        req.getAttributeNames().asIterator().forEachRemaining(name ->
                ctx.setVariable(name, req.getAttribute(name)));

        if (req.getSession(false) != null && req.getSession(false).getAttribute("user") != null) {
            ctx.setVariable("currentUser", req.getSession(false).getAttribute("user"));
        }

        resp.setContentType("text/html;charset=UTF-8");
        engine.process(templateName, ctx, resp.getWriter());
    }
}