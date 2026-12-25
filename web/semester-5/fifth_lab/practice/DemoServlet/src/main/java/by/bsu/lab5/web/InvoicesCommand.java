package by.bsu.lab5.web;

import by.bsu.devteam.dao.JpaUtil;
import by.bsu.devteam.entity.Invoice;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public class InvoicesCommand implements Command {
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            List<Invoice> list = em.createQuery("SELECT i FROM Invoice i ORDER BY i.id", Invoice.class)
                    .getResultList();
            req.setAttribute("invoices", list);
        }
        return "invoices";
    }
}