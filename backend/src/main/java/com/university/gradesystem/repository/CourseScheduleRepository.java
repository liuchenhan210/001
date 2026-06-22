package com.university.gradesystem.repository;

import com.university.gradesystem.entity.CourseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseScheduleRepository extends JpaRepository<CourseSchedule, Long> {
    List<CourseSchedule> findByTeacherId(Long teacherId);
    List<CourseSchedule> findByClazzId(Long clazzId);
    List<CourseSchedule> findByCourseId(Long courseId);
}
