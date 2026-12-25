package by.bsu.lab5.web;

import by.bsu.devteam.dao.JpaUtil;
import by.bsu.devteam.dao.ProjectDao;
import by.bsu.devteam.entity.Invoice;
import by.bsu.devteam.entity.Project;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.math.BigDecimal;

public class CreateInvoiceCommand implements Command {
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            int projectId = Integer.parseInt(req.getParameter("projectId"));
            BigDecimal amount = new BigDecimal(req.getParameter("amount"));

            try (EntityManager em = JpaUtil.getEntityManager()) {
                em.getTransaction().begin();
                Project p = em.find(Project.class, projectId);
                if (p != null) {
                    Invoice inv = new Invoice();
                    inv.setProject(p);
                    inv.setAmount(amount);
                    inv.setPaid(false);
                    em.persist(inv);
                }
                em.getTransaction().commit();
            }
            return "redirect:/DemoThymeleaf/app/invoices";
        }

        // Для GET-запроса загружаем проекты
        req.setAttribute("allProjects", new ProjectDao().findAll());
        return "create-invoice";
    }
}