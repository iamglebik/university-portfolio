package by.bsu.lab7.controllers;

import by.bsu.lab7.entities.Project;
import by.bsu.lab7.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final CustomerService customerService;
    private final TechTaskService techTaskService;
    private final AssignmentService assignmentService;
    private final InvoiceService invoiceService;

    @GetMapping
    public String listProjects(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) Integer customerId,
            Model model) {
        Pageable pagingSort = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<Project> projectPage = (customerId != null)
                ? projectService.findByCustomerId(customerId, pagingSort)
                : projectService.findAll(pagingSort);

        model.addAttribute("projectPage", projectPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("selectedCustomerId", customerId);
        model.addAttribute("customers", customerService.findAll());
        model.addAttribute("techTasks", techTaskService.findAll());
        return "projects";
    }

    @PostMapping
    public String createProject(
            @RequestParam Integer techTaskId,
            @RequestParam BigDecimal cost) {
        projectService.createProject(techTaskId, cost);
        return "redirect:/projects";
    }

    @GetMapping("/{id}")
    public String projectDetails(@PathVariable Integer id, Model model) {
        Project project = projectService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + id));
        model.addAttribute("project", project);
        model.addAttribute("assignments", assignmentService.findByProjectId(id));
        model.addAttribute("invoices", invoiceService.findByProjectId(id));
        return "project-details";
    }
}
