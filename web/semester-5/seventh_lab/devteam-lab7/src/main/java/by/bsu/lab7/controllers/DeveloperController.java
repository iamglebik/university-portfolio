package by.bsu.lab7.controllers;

import by.bsu.lab7.entities.Developer;
import by.bsu.lab7.services.DeveloperService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/developers")
@RequiredArgsConstructor
public class DeveloperController {

    private final DeveloperService developerService;

    @GetMapping
    public String listDevelopers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "false") boolean availableOnly,
            Model model) {
        Pageable pagingSort = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "fullName"));
        Page<Developer> developerPage = availableOnly
                ? developerService.findAvailable(pagingSort)
                : developerService.findAll(pagingSort);

        model.addAttribute("developerPage", developerPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("availableOnly", availableOnly);
        model.addAttribute("newDeveloper", new Developer());
        return "developers";
    }

    @PostMapping
    public String createDeveloper(@ModelAttribute("newDeveloper") Developer developer) {
        developerService.save(developer);
        return "redirect:/developers";
    }

    @PostMapping("/{id}/toggle-busy")
    public String toggleBusy(@PathVariable Integer id) {
        developerService.toggleBusy(id);
        return "redirect:/developers";
    }
}
