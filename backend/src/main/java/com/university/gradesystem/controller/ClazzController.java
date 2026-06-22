package com.university.gradesystem.controller;

import com.university.gradesystem.entity.Clazz;
import com.university.gradesystem.repository.ClazzRepository;
import com.university.gradesystem.repository.CourseScheduleRepository;
import com.university.gradesystem.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clazzes")
public class ClazzController {

    private final ClazzRepository clazzRepository;
    private final StudentRepository studentRepository;
    private final CourseScheduleRepository courseScheduleRepository;

    public ClazzController(ClazzRepository clazzRepository,
                           StudentRepository studentRepository,
                           CourseScheduleRepository courseScheduleRepository) {
        this.clazzRepository = clazzRepository;
        this.studentRepository = studentRepository;
        this.courseScheduleRepository = courseScheduleRepository;
    }

    @GetMapping
    public ResponseEntity<List<Clazz>> findAll() {
        return ResponseEntity.ok(clazzRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Clazz> findById(@PathVariable Long id) {
        return ResponseEntity.ok(clazzRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Clazz not found")));
    }

    @PostMapping
    public ResponseEntity<Clazz> save(@RequestBody Clazz clazz) {
        return ResponseEntity.ok(clazzRepository.save(clazz));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Clazz> update(@PathVariable Long id, @RequestBody Clazz clazz) {
        Clazz existing = clazzRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Clazz not found"));
        if (clazz.getName() != null) existing.setName(clazz.getName());
        if (clazz.getCode() != null) existing.setCode(clazz.getCode());
        if (clazz.getMajor() != null) existing.setMajor(clazz.getMajor());
        if (clazz.getGradeYear() != null) existing.setGradeYear(clazz.getGradeYear());
        if (clazz.getDescription() != null) existing.setDescription(clazz.getDescription());
        return ResponseEntity.ok(clazzRepository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentRepository.findByClazzId(id).forEach(s -> studentRepository.delete(s));
        courseScheduleRepository.findByClazzId(id).forEach(s -> courseScheduleRepository.delete(s));
        clazzRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/major/{majorId}")
    public ResponseEntity<List<Clazz>> findByMajorId(@PathVariable Long majorId) {
        return ResponseEntity.ok(clazzRepository.findByMajorId(majorId));
    }
}
