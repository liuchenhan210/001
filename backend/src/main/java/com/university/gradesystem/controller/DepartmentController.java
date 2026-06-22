package com.university.gradesystem.controller;

import com.university.gradesystem.entity.Department;
import com.university.gradesystem.repository.ClazzRepository;
import com.university.gradesystem.repository.CourseRepository;
import com.university.gradesystem.repository.DepartmentRepository;
import com.university.gradesystem.repository.MajorRepository;
import com.university.gradesystem.repository.TeacherRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentRepository departmentRepository;
    private final MajorRepository majorRepository;
    private final ClazzRepository clazzRepository;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;

    public DepartmentController(DepartmentRepository departmentRepository,
                                MajorRepository majorRepository,
                                ClazzRepository clazzRepository,
                                CourseRepository courseRepository,
                                TeacherRepository teacherRepository) {
        this.departmentRepository = departmentRepository;
        this.majorRepository = majorRepository;
        this.clazzRepository = clazzRepository;
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
    }

    @GetMapping
    public ResponseEntity<List<Department>> findAll() {
        return ResponseEntity.ok(departmentRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Department> findById(@PathVariable Long id) {
        return ResponseEntity.ok(departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found")));
    }

    @PostMapping
    public ResponseEntity<Department> save(@RequestBody Department department) {
        return ResponseEntity.ok(departmentRepository.save(department));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Department> update(@PathVariable Long id, @RequestBody Department department) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        if (department.getName() != null) existing.setName(department.getName());
        if (department.getCode() != null) existing.setCode(department.getCode());
        if (department.getDescription() != null) existing.setDescription(department.getDescription());
        return ResponseEntity.ok(departmentRepository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        majorRepository.findByDepartmentId(id).forEach(m -> {
            clazzRepository.findByMajorId(m.getId()).forEach(c -> clazzRepository.delete(c));
            majorRepository.delete(m);
        });
        courseRepository.findByDepartmentId(id).forEach(c -> courseRepository.delete(c));
        teacherRepository.findByDepartmentId(id).forEach(t -> teacherRepository.delete(t));
        departmentRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
