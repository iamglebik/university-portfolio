package by.bsu.lab5.web;

import by.bsu.devteam.dao.DeveloperDao;
import by.bsu.devteam.entity.Developer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public class DevelopersCommand implements Command {
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        List<Developer> list = new DeveloperDao().findAll();
        req.setAttribute("developers", list);
        return "developers";
    }
}