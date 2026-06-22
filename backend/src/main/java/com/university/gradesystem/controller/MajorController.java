package com.university.gradesystem.controller;

import com.university.gradesystem.entity.Major;
import com.university.gradesystem.repository.ClazzRepository;
import com.university.gradesystem.repository.MajorRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/majors")
public class MajorController {

    private final MajorRepository majorRepository;
    private final ClazzRepository clazzRepository;

    public MajorController(MajorRepository majorRepository, ClazzRepository clazzRepository) {
        this.majorRepository = majorRepository;
        this.clazzRepository = clazzRepository;
    }

    @GetMapping
    public ResponseEntity<List<Major>> findAll() {
        return ResponseEntity.ok(majorRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Major> findById(@PathVariable Long id) {
        return ResponseEntity.ok(majorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Major not found")));
    }

    @PostMapping
    public ResponseEntity<Major> save(@RequestBody Major major) {
        return ResponseEntity.ok(majorRepository.save(major));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Major> update(@PathVariable Long id, @RequestBody Major major) {
        Major existing = majorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Major not found"));
        if (major.getName() != null) existing.setName(major.getName());
        if (major.getCode() != null) existing.setCode(major.getCode());
        if (major.getDepartment() != null) existing.setDepartment(major.getDepartment());
        if (major.getDescription() != null) existing.setDescription(major.getDescription());
        return ResponseEntity.ok(majorRepository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        clazzRepository.findByMajorId(id).forEach(c -> clazzRepository.delete(c));
        majorRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<Major>> findByDepartmentId(@PathVariable Long departmentId) {
        return ResponseEntity.ok(majorRepository.findByDepartmentId(departmentId));
    }
}
