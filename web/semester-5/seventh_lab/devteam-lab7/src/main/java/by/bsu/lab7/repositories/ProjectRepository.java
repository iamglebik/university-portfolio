package by.bsu.lab7.repositories;

import by.bsu.lab7.entities.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Integer> {
    @Override
    Page<Project> findAll(Pageable pageable);

    Page<Project> findByTechTaskCustomerId(Integer customerId, Pageable pageable);
}
