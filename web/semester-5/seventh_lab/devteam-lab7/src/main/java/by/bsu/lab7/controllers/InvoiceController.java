package by.bsu.lab7.controllers;

import by.bsu.lab7.entities.Invoice;
import by.bsu.lab7.services.InvoiceService;
import by.bsu.lab7.services.ProjectService;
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
@RequestMapping("/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final ProjectService projectService;

    @GetMapping
    public String listInvoices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "false") boolean unpaidOnly,
            Model model) {
        Pageable pagingSort = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<Invoice> invoicePage = unpaidOnly
                ? invoiceService.findUnpaid(pagingSort)
                : invoiceService.findAll(pagingSort);

        model.addAttribute("invoicePage", invoicePage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("unpaidOnly", unpaidOnly);
        model.addAttribute("projects", projectService.findAll());
        return "invoices";
    }

    @PostMapping
    public String createInvoice(@RequestParam Integer projectId, @RequestParam BigDecimal amount) {
        invoiceService.createInvoice(projectId, amount);
        return "redirect:/invoices";
    }

    @PostMapping("/{id}/pay")
    public String payInvoice(@PathVariable Integer id) {
        invoiceService.markPaid(id);
        return "redirect:/invoices";
    }
}
