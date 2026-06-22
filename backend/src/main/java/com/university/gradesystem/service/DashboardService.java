package com.university.gradesystem.service;

import com.university.gradesystem.dto.DashboardDTO;
import com.university.gradesystem.dto.GradeDTO;
import com.university.gradesystem.entity.*;
import com.university.gradesystem.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class DashboardService {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final MajorRepository majorRepository;
    private final GradeRepository gradeRepository;
    private final CourseScheduleRepository courseScheduleRepository;
    private final GradeService gradeService;

    public DashboardService(StudentRepository studentRepository,
                            TeacherRepository teacherRepository,
                            CourseRepository courseRepository,
                            MajorRepository majorRepository,
                            GradeRepository gradeRepository,
                            CourseScheduleRepository courseScheduleRepository,
                            GradeService gradeService) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.majorRepository = majorRepository;
        this.gradeRepository = gradeRepository;
        this.courseScheduleRepository = courseScheduleRepository;
        this.gradeService = gradeService;
    }

    public DashboardDTO getDashboardData(User user) {
        DashboardDTO dto = new DashboardDTO();

        switch (user.getRole()) {
            case "ADMIN" -> buildAdminDashboard(dto);
            case "TEACHER" -> buildTeacherDashboard(dto, user);
            case "STUDENT" -> buildStudentDashboard(dto, user);
        }

        return dto;
    }

    private void buildAdminDashboard(DashboardDTO dto) {
        dto.setTotalStudents(studentRepository.count());
        dto.setTotalTeachers(teacherRepository.count());
        dto.setTotalCourses(courseRepository.count());
        dto.setTotalMajors(majorRepository.count());

        List<Grade> allGrades = gradeRepository.findAll();
        if (!allGrades.isEmpty()) {
            double avg = allGrades.stream()
                    .filter(g -> g.getScore() != null)
                    .mapToDouble(Grade::getScore)
                    .average()
                    .orElse(0.0);
            dto.setAverageScore(Math.round(avg * 100.0) / 100.0);
        }

        List<Grade> recent = allGrades.stream()
                .sorted(Comparator.comparing(Grade::getId).reversed())
                .limit(10)
                .toList();
        dto.setRecentGrades(gradeService.convertToDTOList(recent));

        dto.setGradeDistribution(buildGradeDistribution(allGrades));
    }

    private void buildTeacherDashboard(DashboardDTO dto, User user) {
        Teacher teacher = teacherRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        List<CourseSchedule> schedules = courseScheduleRepository.findByTeacherId(teacher.getId());
        dto.setTotalCourses(schedules.size());

        List<Grade> allGrades = new ArrayList<>();
        for (CourseSchedule schedule : schedules) {
            allGrades.addAll(gradeRepository.findByCourseScheduleId(schedule.getId()));
        }

        if (!allGrades.isEmpty()) {
            double avg = allGrades.stream()
                    .filter(g -> g.getScore() != null)
                    .mapToDouble(Grade::getScore)
                    .average()
                    .orElse(0.0);
            dto.setAverageScore(Math.round(avg * 100.0) / 100.0);
        }

        dto.setTotalStudents(allGrades.size());

        List<Grade> recent = allGrades.stream()
                .sorted(Comparator.comparing(Grade::getId).reversed())
                .limit(10)
                .toList();
        dto.setRecentGrades(gradeService.convertToDTOList(recent));

        dto.setGradeDistribution(buildGradeDistribution(allGrades));
    }

    private void buildStudentDashboard(DashboardDTO dto, User user) {
        Student student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        List<Grade> grades = gradeRepository.findByStudentId(student.getId());
        dto.setTotalCourses(grades.size());

        if (!grades.isEmpty()) {
            double avg = grades.stream()
                    .filter(g -> g.getScore() != null)
                    .mapToDouble(Grade::getScore)
                    .average()
                    .orElse(0.0);
            dto.setAverageScore(Math.round(avg * 100.0) / 100.0);
        }

        List<Grade> recent = grades.stream()
                .sorted(Comparator.comparing(Grade::getId).reversed())
                .limit(10)
                .toList();
        dto.setRecentGrades(gradeService.convertToDTOList(recent));

        dto.setGradeDistribution(buildGradeDistribution(grades));
    }

    private Map<String, Long> buildGradeDistribution(List<Grade> grades) {
        Map<String, Long> distribution = new LinkedHashMap<>();
        distribution.put("EXCELLENT", grades.stream().filter(g -> "EXCELLENT".equals(g.getGradeLevel())).count());
        distribution.put("GOOD", grades.stream().filter(g -> "GOOD".equals(g.getGradeLevel())).count());
        distribution.put("AVERAGE", grades.stream().filter(g -> "AVERAGE".equals(g.getGradeLevel())).count());
        distribution.put("PASS", grades.stream().filter(g -> "PASS".equals(g.getGradeLevel())).count());
        distribution.put("FAIL", grades.stream().filter(g -> "FAIL".equals(g.getGradeLevel())).count());
        return distribution;
    }
}
