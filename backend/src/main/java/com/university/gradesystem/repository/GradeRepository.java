package com.university.gradesystem.repository;

import com.university.gradesystem.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {
    Optional<Grade> findByStudentIdAndCourseScheduleId(Long studentId, Long courseScheduleId);
    List<Grade> findByStudentId(Long studentId);
    List<Grade> findByCourseScheduleId(Long courseScheduleId);

    @Query("SELECT AVG(g.score) FROM Grade g WHERE g.courseSchedule.course.id = :courseId")
    Double findAverageScoreByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT AVG(g.score) FROM Grade g WHERE g.student.id = :studentId")
    Double findAverageScoreByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT g.courseSchedule.course.id as courseId, AVG(g.score) as avgScore FROM Grade g GROUP BY g.courseSchedule.course.id")
    List<Object[]> findAverageScoreByCourse();
}
