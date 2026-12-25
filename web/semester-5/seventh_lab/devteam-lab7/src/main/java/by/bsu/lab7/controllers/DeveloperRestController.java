package by.bsu.lab7.controllers;

import by.bsu.lab7.entities.Developer;
import by.bsu.lab7.services.DeveloperService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/developers")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class DeveloperRestController {

    private final DeveloperService developerService;

    public record DeveloperDto(Integer id, String name, String qualification, int salary, boolean busy) {
        public static DeveloperDto fromEntity(Developer d) {
            return new DeveloperDto(d.getId(), d.getFullName(), d.getQualification(), 0, d.isBusy());
        }
    }

    @GetMapping
    public List<DeveloperDto> getAll() {
        return developerService.findAll().stream()
                .map(DeveloperDto::fromEntity)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperDto> getById(@PathVariable Integer id) {
        return developerService.findById(id)
                .map(DeveloperDto::fromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DeveloperDto> create(@RequestBody DeveloperDto dto) {
        Developer developer = new Developer();
        developer.setFullName(dto.name());
        developer.setQualification(dto.qualification());
        developer.setBusy(dto.busy());
        Developer saved = developerService.save(developer);
        return ResponseEntity.status(HttpStatus.CREATED).body(DeveloperDto.fromEntity(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperDto> update(@PathVariable Integer id, @RequestBody DeveloperDto dto) {
        return developerService.findById(id)
                .map(existing -> {
                    existing.setFullName(dto.name());
                    existing.setQualification(dto.qualification());
                    existing.setBusy(dto.busy());
                    return ResponseEntity.ok(DeveloperDto.fromEntity(developerService.save(existing)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (developerService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        developerService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
