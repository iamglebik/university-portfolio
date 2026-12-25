package by.bsu.lab7.controllers;

import by.bsu.lab7.entities.Assignment;
import by.bsu.lab7.services.AssignmentService;
import by.bsu.lab7.services.DeveloperService;
import by.bsu.lab7.services.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final ProjectService projectService;
    private final DeveloperService developerService;

    @GetMapping
    public String listAssignments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {
        Pageable pagingSort = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<Assignment> assignmentPage = assignmentService.findAll(pagingSort);

        model.addAttribute("assignmentPage", assignmentPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("projects", projectService.findAll());
        model.addAttribute("availableDevelopers", developerService.findAvailableList());
        return "assignments";
    }

    @PostMapping
    public String assignDeveloper(
            @RequestParam Integer projectId,
            @RequestParam Integer developerId,
            @RequestParam(defaultValue = "40") int hours,
            RedirectAttributes redirectAttributes) {
        boolean assigned = assignmentService.assignDeveloper(projectId, developerId, hours);
        if (!assigned) {
            redirectAttributes.addFlashAttribute("assignError", true);
        }
        return "redirect:/assignments";
    }

    @PostMapping("/{id}/hours")
    public String addHours(@PathVariable Integer id, @RequestParam int extraHours) {
        assignmentService.addHours(id, extraHours);
        return "redirect:/assignments";
    }
}
