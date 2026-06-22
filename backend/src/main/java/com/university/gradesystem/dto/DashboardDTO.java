package com.university.gradesystem.dto;

import java.util.List;
import java.util.Map;

public class DashboardDTO {

    private long totalStudents;
    private long totalTeachers;
    private long totalCourses;
    private long totalMajors;
    private Double averageScore;
    private List<GradeDTO> recentGrades;
    private Map<String, Long> gradeDistribution;

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalTeachers() {
        return totalTeachers;
    }

    public void setTotalTeachers(long totalTeachers) {
        this.totalTeachers = totalTeachers;
    }

    public long getTotalCourses() {
        return totalCourses;
    }

    public void setTotalCourses(long totalCourses) {
        this.totalCourses = totalCourses;
    }

    public long getTotalMajors() {
        return totalMajors;
    }

    public void setTotalMajors(long totalMajors) {
        this.totalMajors = totalMajors;
    }

    public Double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(Double averageScore) {
        this.averageScore = averageScore;
    }

    public List<GradeDTO> getRecentGrades() {
        return recentGrades;
    }

    public void setRecentGrades(List<GradeDTO> recentGrades) {
        this.recentGrades = recentGrades;
    }

    public Map<String, Long> getGradeDistribution() {
        return gradeDistribution;
    }

    public void setGradeDistribution(Map<String, Long> gradeDistribution) {
        this.gradeDistribution = gradeDistribution;
    }
}
