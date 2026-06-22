package com.university.gradesystem.repository;

import com.university.gradesystem.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByUserId(Long userId);
    Optional<Teacher> findByTeacherNo(String teacherNo);
    List<Teacher> findByDepartmentId(Long departmentId);
}
