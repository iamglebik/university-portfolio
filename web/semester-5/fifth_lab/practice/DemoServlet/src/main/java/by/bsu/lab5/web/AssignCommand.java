package by.bsu.lab5.web;

import by.bsu.devteam.dao.DeveloperDao;
import by.bsu.devteam.dao.JpaUtil;
import by.bsu.devteam.dao.ProjectDao;
import by.bsu.devteam.entity.Assignment;
import by.bsu.devteam.entity.Developer;
import by.bsu.devteam.entity.Project;
import by.bsu.devteam.exception.EntityNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public class AssignCommand implements Command {
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            // --- Логика сохранения (POST) ---
            int projectId = Integer.parseInt(req.getParameter("projectId"));
            int developerId = Integer.parseInt(req.getParameter("developerId"));
            int hours = Integer.parseInt(req.getParameter("hours"));

            try (EntityManager em = JpaUtil.getEntityManager()) {
                em.getTransaction().begin();
                Project project = em.find(Project.class, projectId);
                Developer dev = em.find(Developer.class, developerId);
                if (project == null || dev == null) {
                    em.getTransaction().rollback();
                    throw new EntityNotFoundException("Проект или разработчик не найден");
                }
                Assignment a = new Assignment();
                a.setProject(project);
                a.setDeveloper(dev);
                a.setHours(hours);
                em.persist(a);
                dev.setBusy(true);
                em.merge(dev);
                em.getTransaction().commit();
            }
            return "redirect:/DemoThymeleaf/app/developers"; // Не забудь контекст!
        } else {
            // --- Логика отображения страницы (GET) ---
            // Загружаем списки, чтобы показать их в выпадающих меню
            List<Developer> devs = new DeveloperDao().findAll();
            List<Project> projects = new ProjectDao().findAll();

            req.setAttribute("allDevelopers", devs);
            req.setAttribute("allProjects", projects);

            return "assign";
        }
    }
}