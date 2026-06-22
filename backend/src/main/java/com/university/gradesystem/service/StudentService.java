package com.university.gradesystem.service;

import com.university.gradesystem.entity.Student;
import com.university.gradesystem.entity.User;
import com.university.gradesystem.repository.GradeRepository;
import com.university.gradesystem.repository.StudentRepository;
import com.university.gradesystem.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final GradeRepository gradeRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository,
                          UserRepository userRepository,
                          GradeRepository gradeRepository,
                          PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.gradeRepository = gradeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));
    }

    public Student save(Student student) {
        if (student.getUser() != null) {
            User user = student.getUser();
            if (user.getId() != null) {
                user = userRepository.findById(user.getId())
                        .orElseThrow(() -> new RuntimeException("User not found"));
            } else {
                user.setRole("STUDENT");
                if (user.getPassword() != null) {
                    user.setPassword(passwordEncoder.encode(user.getPassword()));
                }
                user = userRepository.save(user);
            }
            student.setUser(user);
        }
        return studentRepository.save(student);
    }

    public Student update(Long id, Student updated) {
        Student existing = findById(id);
        if (updated.getStudentNo() != null) {
            existing.setStudentNo(updated.getStudentNo());
        }
        if (updated.getGender() != null) {
            existing.setGender(updated.getGender());
        }
        if (updated.getClazz() != null) {
            existing.setClazz(updated.getClazz());
        }
        if (updated.getEnrollmentYear() != null) {
            existing.setEnrollmentYear(updated.getEnrollmentYear());
        }
        if (updated.getStatus() != null) {
            existing.setStatus(updated.getStatus());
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
        return studentRepository.save(existing);
    }

    public void delete(Long id) {
        Student student = findById(id);
        gradeRepository.findByStudentId(id).forEach(g -> gradeRepository.delete(g));
        User user = student.getUser();
        studentRepository.delete(student);
        if (user != null) {
            userRepository.delete(user);
        }
    }

    public List<Student> findByClazzId(Long clazzId) {
        return studentRepository.findByClazzId(clazzId);
    }

    public List<Student> search(String keyword) {
        return studentRepository.findAll().stream()
                .filter(s -> s.getStudentNo().contains(keyword)
                        || s.getUser().getName().contains(keyword)
                        || s.getUser().getUsername().contains(keyword))
                .toList();
    }
}
