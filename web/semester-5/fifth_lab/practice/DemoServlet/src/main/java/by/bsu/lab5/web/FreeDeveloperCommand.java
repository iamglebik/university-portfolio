package by.bsu.lab5.web;

import by.bsu.devteam.dao.JpaUtil;
import by.bsu.devteam.entity.Developer;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class FreeDeveloperCommand implements Command {
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        int devId = Integer.parseInt(req.getParameter("id"));
        try (EntityManager em = JpaUtil.getEntityManager()) {
            em.getTransaction().begin();
            Developer dev = em.find(Developer.class, devId);
            if (dev != null) {
                dev.setBusy(false); // Освобождаем
                em.merge(dev);
            }
            em.getTransaction().commit();
        }
        return "redirect:/DemoThymeleaf/app/developers";
    }
}