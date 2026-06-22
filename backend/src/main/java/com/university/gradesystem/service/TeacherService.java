package com.university.gradesystem.service;

import com.university.gradesystem.entity.Teacher;
import com.university.gradesystem.entity.User;
import com.university.gradesystem.repository.CourseScheduleRepository;
import com.university.gradesystem.repository.TeacherRepository;
import com.university.gradesystem.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final CourseScheduleRepository courseScheduleRepository;
    private final PasswordEncoder passwordEncoder;

    public TeacherService(TeacherRepository teacherRepository,
                          UserRepository userRepository,
                          CourseScheduleRepository courseScheduleRepository,
                          PasswordEncoder passwordEncoder) {
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
        this.courseScheduleRepository = courseScheduleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Teacher> findAll() {
        return teacherRepository.findAll();
    }

    public Teacher findById(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found with id: " + id));
    }

    public Teacher save(Teacher teacher) {
        if (teacher.getUser() != null) {
            User user = teacher.getUser();
            if (user.getId() != null) {
                user = userRepository.findById(user.getId())
                        .orElseThrow(() -> new RuntimeException("User not found"));
            } else {
                user.setRole("TEACHER");
                if (user.getPassword() != null) {
                    user.setPassword(passwordEncoder.encode(user.getPassword()));
                }
                user = userRepository.save(user);
            }
            teacher.setUser(user);
        }
        return teacherRepository.save(teacher);
    }

    public Teacher update(Long id, Teacher updated) {
        Teacher existing = findById(id);
        if (updated.getTeacherNo() != null) {
            existing.setTeacherNo(updated.getTeacherNo());
        }
        if (updated.getDepartment() != null) {
            existing.setDepartment(updated.getDepartment());
        }
        if (updated.getTitle() != null) {
            existing.setTitle(updated.getTitle());
        }
        if (updated.getQualification() != null) {
            existing.setQualification(updated.getQualification());
        }
        if (updated.getUser() != null) {
            User user = existing.getUser();
            User incoming = updated.getUser();
            if (incoming.getUsername() != null) user.setUsername(incoming.getUsername());
            if (incoming.getName() != null) user.setName(incoming.getName());
            if (incoming.getEmail() != null) user.setEmail(incoming.getEmail());
            if (incoming.getPhone() != null) user.setPhone(incoming.getPhone());
            if (incoming.getPassword() != null && !incoming.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(incoming.getPassword()));
            }
            userRepository.save(user);
            existing.setUser(user);
        }
        return teacherRepository.save(existing);
    }

    public void delete(Long id) {
        Teacher teacher = findById(id);
        courseScheduleRepository.findByTeacherId(id).forEach(s -> courseScheduleRepository.delete(s));
        User user = teacher.getUser();
        teacherRepository.delete(teacher);
        if (user != null) {
            userRepository.delete(user);
        }
    }

    public List<Teacher> findByDepartmentId(Long departmentId) {
        return teacherRepository.findByDepartmentId(departmentId);
    }
}
