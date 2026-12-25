package by.bsu.lab5.web;

import by.bsu.devteam.dao.CustomerDao;
import by.bsu.devteam.dao.ProjectDao;
import by.bsu.devteam.entity.Customer;
import by.bsu.devteam.entity.Project;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public class ProjectsCommand implements Command {
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        String customerIdStr = req.getParameter("customerId");
        List<Customer> customers = new CustomerDao().findAll();
        req.setAttribute("allCustomers", customers);

        if (customerIdStr == null || customerIdStr.isEmpty()) {
            return "projects"; // Просто форма выбора
        }

        int customerId = Integer.parseInt(customerIdStr);
        List<Project> list = new ProjectDao().findByCustomer(customerId);
        req.setAttribute("projects", list);
        req.setAttribute("selectedCustomerId", customerId);
        return "projects";
    }
}