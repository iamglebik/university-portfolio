package by.bsu.lab7.services;

import by.bsu.lab7.entities.TechTask;
import by.bsu.lab7.repositories.TechTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TechTaskService {

    private final TechTaskRepository techTaskRepository;

    public Page<TechTask> findAll(Pageable pageable) {
        return techTaskRepository.findAll(pageable);
    }

    public List<TechTask> findAll() {
        return techTaskRepository.findAll();
    }

    public Optional<TechTask> findById(Integer id) {
        return techTaskRepository.findById(id);
    }

    public TechTask save(TechTask techTask) {
        return techTaskRepository.save(techTask);
    }
}
