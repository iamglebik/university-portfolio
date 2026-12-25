package by.bsu.lab5.web;

import by.bsu.devteam.dao.DeveloperDao;
import by.bsu.devteam.dao.ProjectDao;
import by.bsu.devteam.entity.Developer;
import by.bsu.devteam.entity.Project;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public class ProjectDevelopersCommand implements Command {
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        String projectIdStr = req.getParameter("projectId");

        // Если ID проекта не передан - показываем форму выбора
        if (projectIdStr == null || projectIdStr.isEmpty()) {
            List<Project> projects = new ProjectDao().findAll();
            req.setAttribute("allProjects", projects);
            return "project-devs"; // Шаблон сам решит, что показать
        }

        // Если ID передан - показываем разработчиков
        int projectId = Integer.parseInt(projectIdStr);
        List<Developer> list = new DeveloperDao().findByProject(projectId);
        req.setAttribute("developers", list);
        req.setAttribute("selectedProjectId", projectId);

        List<Project> projects = new ProjectDao().findAll(); // Для выпадающего списка
        req.setAttribute("allProjects", projects);

        return "project-devs";
    }
}