package by.bsu.lab7.repositories;

import by.bsu.lab7.entities.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    @Override
    Page<Customer> findAll(Pageable pageable);
}
