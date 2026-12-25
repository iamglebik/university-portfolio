package by.bsu.lab7.services;

import by.bsu.lab7.entities.Invoice;
import by.bsu.lab7.entities.Project;
import by.bsu.lab7.repositories.InvoiceRepository;
import by.bsu.lab7.repositories.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ProjectRepository projectRepository;

    public Page<Invoice> findAll(Pageable pageable) {
        return invoiceRepository.findAll(pageable);
    }

    public Page<Invoice> findUnpaid(Pageable pageable) {
        return invoiceRepository.findByPaidFalse(pageable);
    }

    public List<Invoice> findByProjectId(Integer projectId) {
        return invoiceRepository.findByProjectId(projectId);
    }

    @Transactional
    public boolean markPaid(Integer invoiceId) {
        return invoiceRepository.findById(invoiceId).map(invoice -> {
            invoice.setPaid(true);
            invoiceRepository.save(invoice);
            return true;
        }).orElse(false);
    }

    @Transactional
    public Invoice createInvoice(Integer projectId, BigDecimal amount) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));
        Invoice invoice = new Invoice();
        invoice.setProject(project);
        invoice.setAmount(amount != null ? amount : BigDecimal.ZERO);
        invoice.setPaid(false);
        return invoiceRepository.save(invoice);
    }

    public long count() {
        return invoiceRepository.count();
    }
}
