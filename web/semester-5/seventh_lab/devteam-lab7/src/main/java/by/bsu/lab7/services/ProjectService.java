package by.bsu.lab7.services;

import by.bsu.lab7.entities.Project;
import by.bsu.lab7.entities.TechTask;
import by.bsu.lab7.repositories.ProjectRepository;
import by.bsu.lab7.repositories.TechTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TechTaskRepository techTaskRepository;

    public Page<Project> findAll(Pageable pageable) {
        return projectRepository.findAll(pageable);
    }

    public Page<Project> findByCustomerId(Integer customerId, Pageable pageable) {
        return projectRepository.findByTechTaskCustomerId(customerId, pageable);
    }

    public List<Project> findAll() {
        return projectRepository.findAll();
    }

    public Optional<Project> findById(Integer id) {
        return projectRepository.findById(id);
    }

    @Transactional
    public Project createProject(Integer techTaskId, BigDecimal cost) {
        TechTask techTask = techTaskRepository.findById(techTaskId)
                .orElseThrow(() -> new IllegalArgumentException("TechTask not found: " + techTaskId));
        Project project = new Project();
        project.setTechTask(techTask);
        project.setCost(cost != null ? cost : BigDecimal.ZERO);
        project.setCreatedAt(LocalDate.now());
        return projectRepository.save(project);
    }

    public long count() {
        return projectRepository.count();
    }
}
