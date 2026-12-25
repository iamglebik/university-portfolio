package by.bsu.lab7.repositories;

import by.bsu.lab7.entities.Developer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeveloperRepository extends JpaRepository<Developer, Integer> {
    @Override
    Page<Developer> findAll(Pageable pageable);

    Page<Developer> findByBusyFalse(Pageable pageable);

    List<Developer> findByBusyFalse();
}
