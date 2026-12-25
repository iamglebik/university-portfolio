package by.bsu.lab7.repositories;

import by.bsu.lab7.entities.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {
    @Override
    Page<Invoice> findAll(Pageable pageable);

    Page<Invoice> findByPaidFalse(Pageable pageable);

    List<Invoice> findByProjectId(Integer projectId);
}
