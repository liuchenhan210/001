package com.university.gradesystem.repository;

import com.university.gradesystem.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByStudentNo(String studentNo);
    List<Student> findByClazzId(Long clazzId);

    @Query("SELECT s FROM Student s WHERE s.clazz.major.department.id = :deptId")
    List<Student> findByDepartmentId(@Param("deptId") Long deptId);

    long countByStatus(String status);
}
