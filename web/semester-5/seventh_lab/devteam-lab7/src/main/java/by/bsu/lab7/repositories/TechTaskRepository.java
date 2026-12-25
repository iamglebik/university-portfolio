package by.bsu.lab7.repositories;

import by.bsu.lab7.entities.TechTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TechTaskRepository extends JpaRepository<TechTask, Integer> {
    @Override
    Page<TechTask> findAll(Pageable pageable);
}
