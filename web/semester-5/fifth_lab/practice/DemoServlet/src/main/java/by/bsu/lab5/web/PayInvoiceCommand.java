package by.bsu.lab5.web;

import by.bsu.devteam.dao.JpaUtil;
import by.bsu.devteam.entity.Invoice;
import by.bsu.devteam.exception.EntityNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class PayInvoiceCommand implements Command {
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            int invoiceId = Integer.parseInt(req.getParameter("invoiceId"));
            try (EntityManager em = JpaUtil.getEntityManager()) {
                em.getTransaction().begin();
                Invoice inv = em.find(Invoice.class, invoiceId);
                if (inv == null) {
                    em.getTransaction().rollback();
                    throw new EntityNotFoundException("Счёт не найден: " + invoiceId);
                }
                inv.setPaid(true);
                em.merge(inv);
                em.getTransaction().commit();
            }
            return "redirect:/DemoThymeleaf/app/developers";
        }
        return "invoices";
    }
}