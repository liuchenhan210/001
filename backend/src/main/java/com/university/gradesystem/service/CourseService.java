package com.university.gradesystem.service;

import com.university.gradesystem.entity.Course;
import com.university.gradesystem.repository.CourseRepository;
import com.university.gradesystem.repository.CourseScheduleRepository;
import com.university.gradesystem.repository.GradeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseScheduleRepository courseScheduleRepository;
    private final GradeRepository gradeRepository;

    public CourseService(CourseRepository courseRepository,
                         CourseScheduleRepository courseScheduleRepository,
                         GradeRepository gradeRepository) {
        this.courseRepository = courseRepository;
        this.courseScheduleRepository = courseScheduleRepository;
        this.gradeRepository = gradeRepository;
    }

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public Course findById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));
    }

    public Course save(Course course) {
        return courseRepository.save(course);
    }

    public Course update(Long id, Course updated) {
        Course existing = findById(id);
        if (updated.getName() != null) {
            existing.setName(updated.getName());
        }
        if (updated.getCode() != null) {
            existing.setCode(updated.getCode());
        }
        if (updated.getCredits() != null) {
            existing.setCredits(updated.getCredits());
        }
        if (updated.getHours() != null) {
            existing.setHours(updated.getHours());
        }
        if (updated.getDepartment() != null) {
            existing.setDepartment(updated.getDepartment());
        }
        if (updated.getType() != null) {
            existing.setType(updated.getType());
        }
        if (updated.getDescription() != null) {
            existing.setDescription(updated.getDescription());
        }
        return courseRepository.save(existing);
    }

    public void delete(Long id) {
        courseScheduleRepository.findByCourseId(id).forEach(s -> {
            gradeRepository.findByCourseScheduleId(s.getId()).forEach(g -> gradeRepository.delete(g));
            courseScheduleRepository.delete(s);
        });
        courseRepository.deleteById(id);
    }

    public List<Course> findByDepartmentId(Long departmentId) {
        return courseRepository.findByDepartmentId(departmentId);
    }
}
