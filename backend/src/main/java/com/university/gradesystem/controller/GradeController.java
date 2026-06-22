package com.university.gradesystem.controller;

import com.university.gradesystem.dto.GradeDTO;
import com.university.gradesystem.entity.*;
import com.university.gradesystem.repository.*;
import com.university.gradesystem.service.GradeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/grades")
public class GradeController {

    private final GradeService gradeService;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CourseScheduleRepository courseScheduleRepository;

    public GradeController(GradeService gradeService,
                           StudentRepository studentRepository,
                           TeacherRepository teacherRepository,
                           CourseScheduleRepository courseScheduleRepository) {
        this.gradeService = gradeService;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.courseScheduleRepository = courseScheduleRepository;
    }

    @GetMapping
    public ResponseEntity<List<GradeDTO>> findAll(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long majorId,
            @RequestParam(required = false) Long clazzId,
            @RequestParam(required = false) Long courseId) {
        List<Grade> allGrades = gradeService.findAll();
        List<GradeDTO> dtos = gradeService.convertToDTOList(allGrades);
        if (departmentId != null) {
            dtos = dtos.stream().filter(d -> gradeService.isStudentInDepartment(d.getStudentId(), departmentId)).toList();
        }
        if (majorId != null) {
            dtos = dtos.stream().filter(d -> gradeService.isStudentInMajor(d.getStudentId(), majorId)).toList();
        }
        if (clazzId != null) {
            dtos = dtos.stream().filter(d -> gradeService.isStudentInClazz(d.getStudentId(), clazzId)).toList();
        }
        if (courseId != null) {
            dtos = dtos.stream().filter(d -> d.getCourseId().equals(courseId)).toList();
        }
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<GradeDTO>> findByStudentId(@PathVariable Long studentId) {
        return ResponseEntity.ok(gradeService.getStudentGrades(studentId));
    }

    @GetMapping("/course-schedule/{scheduleId}")
    public ResponseEntity<List<GradeDTO>> findByCourseScheduleId(@PathVariable Long scheduleId) {
        return ResponseEntity.ok(gradeService.getCourseGrades(scheduleId));
    }

    @PostMapping
    public ResponseEntity<Grade> saveOrUpdate(@RequestBody GradeDTO dto) {
        return ResponseEntity.ok(gradeService.saveOrUpdate(dto));
    }

    @PostMapping("/batch")
    public ResponseEntity<?> saveBatch(@RequestBody Map<String, Object> payload) {
        try {
            Long scheduleId = Long.valueOf(payload.get("scheduleId").toString());
            List<Map<String, Object>> grades = (List<Map<String, Object>>) payload.get("grades");
            List<Grade> saved = new ArrayList<>();
            for (Map<String, Object> g : grades) {
                Long studentId = Long.valueOf(g.get("studentId").toString());
                Object scoreObj = g.get("score");
                if (scoreObj == null) continue;
                Double score = Double.valueOf(scoreObj.toString());
                GradeDTO dto = new GradeDTO();
                dto.setStudentId(studentId);
                dto.setCourseScheduleId(scheduleId);
                dto.setScore(score);
                saved.add(gradeService.saveOrUpdate(dto));
            }
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("批量保存失败: " + e.getMessage());
        }
    }

    @GetMapping("/my-grades")
    public ResponseEntity<List<GradeDTO>> getMyGrades(Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return ResponseEntity.ok(gradeService.getStudentGrades(student.getId()));
    }

    @GetMapping("/my-courses")
    public ResponseEntity<List<CourseSchedule>> getMyCourses(Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        Teacher teacher = teacherRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        return ResponseEntity.ok(courseScheduleRepository.findByTeacherId(teacher.getId()));
    }
}
