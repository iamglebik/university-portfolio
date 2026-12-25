package by.bsu.lab7.services;

import by.bsu.lab7.entities.Developer;
import by.bsu.lab7.repositories.DeveloperRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DeveloperService {

    private final DeveloperRepository developerRepository;

    public Page<Developer> findAll(Pageable pageable) {
        return developerRepository.findAll(pageable);
    }

    public Page<Developer> findAvailable(Pageable pageable) {
        return developerRepository.findByBusyFalse(pageable);
    }

    public List<Developer> findAvailableList() {
        return developerRepository.findByBusyFalse();
    }

    public List<Developer> findAll() {
        return developerRepository.findAll();
    }

    public Optional<Developer> findById(Integer id) {
        return developerRepository.findById(id);
    }

    public Developer save(Developer developer) {
        return developerRepository.save(developer);
    }

    @Transactional
    public void toggleBusy(Integer id) {
        developerRepository.findById(id).ifPresent(dev -> {
            dev.setBusy(!dev.isBusy());
            developerRepository.save(dev);
        });
    }

    public long count() {
        return developerRepository.count();
    }

    @Transactional
    public void deleteById(Integer id) {
        developerRepository.deleteById(id);
    }
}
