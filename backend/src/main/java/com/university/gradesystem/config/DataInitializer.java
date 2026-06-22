package com.university.gradesystem.config;

import com.university.gradesystem.entity.*;
import com.university.gradesystem.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final MajorRepository majorRepository;
    private final ClazzRepository clazzRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final CourseScheduleRepository courseScheduleRepository;
    private final GradeRepository gradeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           DepartmentRepository departmentRepository,
                           MajorRepository majorRepository,
                           ClazzRepository clazzRepository,
                           StudentRepository studentRepository,
                           TeacherRepository teacherRepository,
                           CourseRepository courseRepository,
                           CourseScheduleRepository courseScheduleRepository,
                           GradeRepository gradeRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.majorRepository = majorRepository;
        this.clazzRepository = clazzRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.courseScheduleRepository = courseScheduleRepository;
        this.gradeRepository = gradeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        // Departments
        Department csDept = createDepartment("计算机科学与技术学院", "CS", "计算机科学与技术相关专业");
        Department mathDept = createDepartment("数学与统计学院", "MATH", "数学与统计相关专业");
        Department foreignDept = createDepartment("外国语学院", "FL", "外国语相关专业");

        // Majors
        Major csMajor = createMajor("计算机科学与技术", "CS001", csDept, "计算机科学与技术专业");
        Major seMajor = createMajor("软件工程", "SE001", csDept, "软件工程专业");
        Major mathMajor = createMajor("数学与应用数学", "MATH001", mathDept, "数学与应用数学专业");
        Major statsMajor = createMajor("统计学", "STATS001", mathDept, "统计学专业");
        Major englishMajor = createMajor("英语", "ENG001", foreignDept, "英语专业");
        Major japaneseMajor = createMajor("日语", "JP001", foreignDept, "日语专业");

        List<Major> allMajors = List.of(csMajor, seMajor, mathMajor, statsMajor, englishMajor, japaneseMajor);

        // Clazzes
        List<Clazz> allClazzes = new ArrayList<>();
        for (Major major : allMajors) {
            for (int year = 2022; year <= 2024; year++) {
                Clazz clazz = new Clazz();
                clazz.setName(major.getName() + year + "级");
                clazz.setCode(major.getCode() + "-" + year);
                clazz.setMajor(major);
                clazz.setGradeYear(year);
                clazz.setDescription(major.getName() + year + "级班级");
                allClazzes.add(clazzRepository.save(clazz));
            }
        }

        // Admin user
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole("ADMIN");
        admin.setName("系统管理员");
        admin.setEmail("admin@university.edu");
        userRepository.save(admin);

        // Teacher users
        String[][] teacherData = {
                {"teacher001", "张教授", "zhang@university.edu", "13800138001"},
                {"teacher002", "李教授", "li@university.edu", "13800138002"},
                {"teacher003", "王教授", "wang@university.edu", "13800138003"},
                {"teacher004", "赵教授", "zhao@university.edu", "13800138004"},
                {"teacher005", "陈教授", "chen@university.edu", "13800138005"},
                {"teacher006", "刘教授", "liu@university.edu", "13800138006"}
        };

        String[][] teacherNoData = {
                {"T001", "PROFESSOR", "博士"},
                {"T002", "ASSOCIATE_PROFESSOR", "博士"},
                {"T003", "LECTURER", "硕士"},
                {"T004", "ASSOCIATE_PROFESSOR", "博士"},
                {"T005", "PROFESSOR", "博士"},
                {"T006", "LECTURER", "硕士"}
        };

        List<Teacher> teachers = new ArrayList<>();
        for (int i = 0; i < teacherData.length; i++) {
            User teacherUser = new User();
            teacherUser.setUsername(teacherData[i][0]);
            teacherUser.setPassword(passwordEncoder.encode("123456"));
            teacherUser.setRole("TEACHER");
            teacherUser.setName(teacherData[i][1]);
            teacherUser.setEmail(teacherData[i][2]);
            teacherUser.setPhone(teacherData[i][3]);
            userRepository.save(teacherUser);

            Teacher teacher = new Teacher();
            teacher.setUser(teacherUser);
            teacher.setTeacherNo(teacherNoData[i][0]);
            Department dept = (i < 2) ? csDept : (i < 4) ? mathDept : foreignDept;
            teacher.setDepartment(dept);
            teacher.setTitle(teacherNoData[i][1]);
            teacher.setQualification(teacherNoData[i][2]);
            teachers.add(teacherRepository.save(teacher));
        }

        // Student users
        String[][] studentUserData = {
                {"student001", "张三", "stu001@university.edu", "13900139001"},
                {"student002", "李四", "stu002@university.edu", "13900139002"},
                {"student003", "王五", "stu003@university.edu", "13900139003"},
                {"student004", "赵六", "stu004@university.edu", "13900139004"},
                {"student005", "钱七", "stu005@university.edu", "13900139005"},
                {"student006", "孙八", "stu006@university.edu", "13900139006"},
                {"student007", "周九", "stu007@university.edu", "13900139007"},
                {"student008", "吴十", "stu008@university.edu", "13900139008"},
                {"student009", "郑一", "stu009@university.edu", "13900139009"},
                {"student010", "冯二", "stu010@university.edu", "13900139010"}
        };

        String[] studentNos = {"S2022001", "S2022002", "S2022003", "S2022004", "S2022005",
                               "S2023001", "S2023002", "S2023003", "S2023004", "S2023005"};

        Random rand = new Random();
        List<Student> students = new ArrayList<>();
        for (int i = 0; i < studentUserData.length; i++) {
            User stuUser = new User();
            stuUser.setUsername(studentUserData[i][0]);
            stuUser.setPassword(passwordEncoder.encode("123456"));
            stuUser.setRole("STUDENT");
            stuUser.setName(studentUserData[i][1]);
            stuUser.setEmail(studentUserData[i][2]);
            stuUser.setPhone(studentUserData[i][3]);
            userRepository.save(stuUser);

            Student student = new Student();
            student.setUser(stuUser);
            student.setStudentNo(studentNos[i]);
            student.setClazz(allClazzes.get(rand.nextInt(allClazzes.size())));
            student.setEnrollmentYear(2022 + (i / 5));
            student.setStatus("STUDYING");
            student.setGender(i % 2 == 0 ? "男" : "女");
            students.add(studentRepository.save(student));
        }

        // Courses
        String[][] courseData = {
                {"高等数学", "C001", "6.0", "96", "COMPULSORY", "高等数学课程"},
                {"线性代数", "C002", "4.0", "64", "COMPULSORY", "线性代数课程"},
                {"程序设计基础", "C003", "4.0", "64", "COMPULSORY", "程序设计基础课程"},
                {"数据结构", "C004", "4.0", "64", "COMPULSORY", "数据结构课程"},
                {"操作系统", "C005", "3.0", "48", "COMPULSORY", "操作系统课程"},
                {"计算机网络", "C006", "3.0", "48", "COMPULSORY", "计算机网络课程"},
                {"数据库原理", "C007", "3.0", "48", "COMPULSORY", "数据库原理课程"},
                {"软件工程", "C008", "3.0", "48", "ELECTIVE", "软件工程课程"},
                {"英语阅读", "C009", "2.0", "32", "COMPULSORY", "英语阅读课程"},
                {"日语会话", "C010", "2.0", "32", "ELECTIVE", "日语会话课程"}
        };

        List<Course> courses = new ArrayList<>();
        Department[] courseDepts = {mathDept, mathDept, csDept, csDept, csDept, csDept, csDept, csDept, foreignDept, foreignDept};
        for (int i = 0; i < courseData.length; i++) {
            Course course = new Course();
            course.setName(courseData[i][0]);
            course.setCode(courseData[i][1]);
            course.setCredits(Double.parseDouble(courseData[i][2]));
            course.setHours(Integer.parseInt(courseData[i][3]));
            course.setDepartment(courseDepts[i]);
            course.setType(courseData[i][4]);
            course.setDescription(courseData[i][5]);
            courses.add(courseRepository.save(course));
        }

        // Course Schedules
        List<CourseSchedule> schedules = new ArrayList<>();
        for (int i = 0; i < courses.size(); i++) {
            CourseSchedule schedule = new CourseSchedule();
            schedule.setCourse(courses.get(i));
            schedule.setTeacher(teachers.get(i % teachers.size()));
            schedule.setClazz(allClazzes.get(i % allClazzes.size()));
            schedule.setSemester(i % 2 == 0 ? "SPRING" : "AUTUMN");
            schedule.setYear(2024);
            schedule.setStatus("FINISHED");
            schedules.add(courseScheduleRepository.save(schedule));
        }

        // Sample Grades
        String[] gradeLevels = {"EXCELLENT", "GOOD", "AVERAGE", "PASS", "FAIL"};
        Double[] gradePoints = {4.0, 3.0, 2.0, 1.0, 0.0};

        for (int i = 0; i < students.size(); i++) {
            for (int j = 0; j < Math.min(5, schedules.size()); j++) {
                Grade grade = new Grade();
                grade.setStudent(students.get(i));
                grade.setCourseSchedule(schedules.get(j));

                double score = 40 + rand.nextDouble() * 60;
                score = Math.round(score * 100.0) / 100.0;
                grade.setScore(score);

                int levelIndex;
                if (score >= 90) levelIndex = 0;
                else if (score >= 80) levelIndex = 1;
                else if (score >= 70) levelIndex = 2;
                else if (score >= 60) levelIndex = 3;
                else levelIndex = 4;

                grade.setGradeLevel(gradeLevels[levelIndex]);
                grade.setGradePoint(gradePoints[levelIndex]);
                grade.setRemark("成绩正常");
                gradeRepository.save(grade);
            }
        }
    }

    private Department createDepartment(String name, String code, String description) {
        Department dept = new Department();
        dept.setName(name);
        dept.setCode(code);
        dept.setDescription(description);
        return departmentRepository.save(dept);
    }

    private Major createMajor(String name, String code, Department department, String description) {
        Major major = new Major();
        major.setName(name);
        major.setCode(code);
        major.setDepartment(department);
        major.setDescription(description);
        return majorRepository.save(major);
    }
}
