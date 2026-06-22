package com.university.gradesystem.service;

import com.university.gradesystem.dto.GradeDTO;
import com.university.gradesystem.entity.*;
import com.university.gradesystem.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class GradeService {

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final CourseScheduleRepository courseScheduleRepository;

    public GradeService(GradeRepository gradeRepository,
                        StudentRepository studentRepository,
                        CourseScheduleRepository courseScheduleRepository) {
        this.gradeRepository = gradeRepository;
        this.studentRepository = studentRepository;
        this.courseScheduleRepository = courseScheduleRepository;
    }

    public List<Grade> findAll() {
        return gradeRepository.findAll();
    }

    public List<Grade> findByStudentId(Long studentId) {
        return gradeRepository.findByStudentId(studentId);
    }

    public List<Grade> findByCourseScheduleId(Long courseScheduleId) {
        return gradeRepository.findByCourseScheduleId(courseScheduleId);
    }

    public Grade saveOrUpdate(GradeDTO dto) {
        Student student = studentRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));
        CourseSchedule courseSchedule = courseScheduleRepository.findById(dto.getCourseScheduleId())
                .orElseThrow(() -> new RuntimeException("Course schedule not found"));

        Grade grade = gradeRepository
                .findByStudentIdAndCourseScheduleId(dto.getStudentId(), dto.getCourseScheduleId())
                .orElse(new Grade());

        grade.setStudent(student);
        grade.setCourseSchedule(courseSchedule);
        grade.setScore(dto.getScore());
        grade.setRemark(dto.getRemark());

        calculateGradeLevelAndPoint(grade);

        return gradeRepository.save(grade);
    }

    private void calculateGradeLevelAndPoint(Grade grade) {
        Double score = grade.getScore();
        if (score == null) {
            grade.setGradeLevel(null);
            grade.setGradePoint(null);
            return;
        }

        String level;
        Double point;

        if (score >= 90) {
            level = "EXCELLENT";
            point = 4.0;
        } else if (score >= 80) {
            level = "GOOD";
            point = 3.0;
        } else if (score >= 70) {
            level = "AVERAGE";
            point = 2.0;
        } else if (score >= 60) {
            level = "PASS";
            point = 1.0;
        } else {
            level = "FAIL";
            point = 0.0;
        }

        grade.setGradeLevel(level);
        grade.setGradePoint(point);
    }

    public List<GradeDTO> getStudentGrades(Long studentId) {
        List<Grade> grades = gradeRepository.findByStudentId(studentId);
        return convertToDTOList(grades);
    }

    public List<GradeDTO> getCourseGrades(Long courseScheduleId) {
        List<Grade> grades = gradeRepository.findByCourseScheduleId(courseScheduleId);
        return convertToDTOList(grades);
    }

    public Double getStudentAverageScore(Long studentId) {
        return gradeRepository.findAverageScoreByStudentId(studentId);
    }

    private GradeDTO convertToDTO(Grade grade) {
        GradeDTO dto = new GradeDTO();
        dto.setGradeId(grade.getId());
        dto.setStudentId(grade.getStudent().getId());
        dto.setStudentNo(grade.getStudent().getStudentNo());
        dto.setStudentName(grade.getStudent().getUser().getName());
        dto.setClazzName(grade.getStudent().getClazz() != null ? grade.getStudent().getClazz().getName() : null);
        dto.setCourseId(grade.getCourseSchedule().getCourse().getId());
        dto.setCourseName(grade.getCourseSchedule().getCourse().getName());
        dto.setCourseScheduleId(grade.getCourseSchedule().getId());
        dto.setScore(grade.getScore());
        dto.setGradePoint(grade.getGradePoint());
        dto.setGradeLevel(grade.getGradeLevel());
        dto.setRemark(grade.getRemark());
        dto.setSemester(grade.getCourseSchedule().getSemester());
        dto.setYear(grade.getCourseSchedule().getYear());
        dto.setCredits(grade.getCourseSchedule().getCourse().getCredits());
        return dto;
    }

    public List<GradeDTO> convertToDTOList(List<Grade> grades) {
        List<GradeDTO> list = new ArrayList<>();
        for (Grade grade : grades) {
            list.add(convertToDTO(grade));
        }
        return list;
    }

    public boolean isStudentInClazz(Long studentId, Long clazzId) {
        return studentRepository.findById(studentId)
                .map(s -> s.getClazz() != null && s.getClazz().getId().equals(clazzId))
                .orElse(false);
    }

    public boolean isStudentInMajor(Long studentId, Long majorId) {
        return studentRepository.findById(studentId)
                .map(s -> s.getClazz() != null && s.getClazz().getMajor() != null && s.getClazz().getMajor().getId().equals(majorId))
                .orElse(false);
    }

    public boolean isStudentInDepartment(Long studentId, Long departmentId) {
        return studentRepository.findById(studentId)
                .map(s -> s.getClazz() != null && s.getClazz().getMajor() != null && s.getClazz().getMajor().getDepartment() != null
                        && s.getClazz().getMajor().getDepartment().getId().equals(departmentId))
                .orElse(false);
    }
}
