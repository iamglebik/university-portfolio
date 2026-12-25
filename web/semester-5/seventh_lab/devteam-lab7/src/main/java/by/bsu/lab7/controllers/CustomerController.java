package by.bsu.lab7.controllers;

import by.bsu.lab7.entities.Customer;
import by.bsu.lab7.services.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public String listCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {
        Pageable pagingSort = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<Customer> customerPage = customerService.findAll(pagingSort);
        model.addAttribute("customerPage", customerPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("newCustomer", new Customer());
        return "customers";
    }

    @PostMapping
    public String createCustomer(@ModelAttribute("newCustomer") Customer customer) {
        customerService.save(customer);
        return "redirect:/customers";
    }
}
