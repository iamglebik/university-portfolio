package by.bsu.lab7.controllers;

import by.bsu.lab7.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CustomerService customerService;
    private final DeveloperService developerService;
    private final ProjectService projectService;
    private final AssignmentService assignmentService;
    private final InvoiceService invoiceService;

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("user", "Admin");
        model.addAttribute("customerCount", customerService.count());
        model.addAttribute("developerCount", developerService.count());
        model.addAttribute("projectCount", projectService.count());
        model.addAttribute("assignmentCount", assignmentService.count());
        model.addAttribute("invoiceCount", invoiceService.count());
        return "home";
    }
}
