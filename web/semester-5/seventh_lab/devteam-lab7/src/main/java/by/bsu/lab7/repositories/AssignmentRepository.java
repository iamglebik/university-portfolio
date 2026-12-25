package by.bsu.lab7.repositories;

import by.bsu.lab7.entities.Assignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Integer> {
    @Override
    Page<Assignment> findAll(Pageable pageable);

    List<Assignment> findByProjectId(Integer projectId);

    Optional<Assignment> findByProjectIdAndDeveloperId(Integer projectId, Integer developerId);
}
