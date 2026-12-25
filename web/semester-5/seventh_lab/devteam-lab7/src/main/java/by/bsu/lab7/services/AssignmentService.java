package by.bsu.lab7.services;

import by.bsu.lab7.entities.Assignment;
import by.bsu.lab7.entities.Developer;
import by.bsu.lab7.entities.Project;
import by.bsu.lab7.repositories.AssignmentRepository;
import by.bsu.lab7.repositories.DeveloperRepository;
import by.bsu.lab7.repositories.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public Page<Assignment> findAll(Pageable pageable) {
        return assignmentRepository.findAll(pageable);
    }

    public List<Assignment> findByProjectId(Integer projectId) {
        return assignmentRepository.findByProjectId(projectId);
    }

    @Transactional
    public boolean assignDeveloper(Integer projectId, Integer developerId, int hours) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new IllegalArgumentException("Developer not found: " + developerId));

        if (developer.isBusy()) {
            return false;
        }
        if (assignmentRepository.findByProjectIdAndDeveloperId(projectId, developerId).isPresent()) {
            return false;
        }

        Assignment assignment = new Assignment();
        assignment.setProject(project);
        assignment.setDeveloper(developer);
        assignment.setHours(Math.max(0, hours));
        assignmentRepository.save(assignment);

        developer.setBusy(true);
        developerRepository.save(developer);
        return true;
    }

    @Transactional
    public void addHours(Integer assignmentId, int extraHours) {
        assignmentRepository.findById(assignmentId).ifPresent(a -> {
            a.setHours(Math.max(0, a.getHours() + extraHours));
            assignmentRepository.save(a);
        });
    }

    public long count() {
        return assignmentRepository.count();
    }
}
