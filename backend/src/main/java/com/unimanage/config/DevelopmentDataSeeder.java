package com.unimanage.config;

import com.unimanage.entity.*;
import com.unimanage.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("dev")
public class DevelopmentDataSeeder {
    @Bean CommandLineRunner seed(UserAccountRepository users, DepartmentRepository departments, StudentRepository students,
        TeacherRepository teachers, CourseRepository courses, PasswordEncoder passwords){
        return args -> {
            if(users.count()>0) return;
            var admin=new UserAccount();admin.setUsername("admin");admin.setEmail("admin@unimanage.local");admin.setPasswordHash(passwords.encode("AdminPass123!"));admin.setRole(com.unimanage.entity.Role.ADMIN);users.save(admin);
            var dept=new Department();dept.setCode("CSE");dept.setName("Computer Science");dept.setDescription("Computer Science and Engineering");departments.save(dept);
            var teacherUser=new UserAccount();teacherUser.setUsername("teacher");teacherUser.setEmail("teacher@unimanage.local");teacherUser.setPasswordHash(passwords.encode("TeacherPass123!"));teacherUser.setRole(com.unimanage.entity.Role.TEACHER);users.save(teacherUser);
            var teacher=new Teacher();teacher.setEmployeeId("T001");teacher.setFirstName("Taylor");teacher.setLastName("Teacher");teacher.setEmail("teacher@unimanage.local");teacher.setDepartment(dept);teacher.setDesignation("Assistant Professor");teacher.setUserAccount(teacherUser);teachers.save(teacher);
            var studentUser=new UserAccount();studentUser.setUsername("student");studentUser.setEmail("student@unimanage.local");studentUser.setPasswordHash(passwords.encode("StudentPass123!"));studentUser.setRole(com.unimanage.entity.Role.STUDENT);users.save(studentUser);
            var student=new Student();student.setRegistrationNumber("STU001");student.setFirstName("Sam");student.setLastName("Student");student.setEmail("student@unimanage.local");student.setDepartment(dept);student.setCurrentSemester(1);student.setUserAccount(studentUser);students.save(student);
            var course=new Course();course.setCode("CS101");course.setName("Introduction to Computing");course.setDescription("Foundations of computing");course.setCredits(3);course.setDepartment(dept);course.setSemester(1);course.setAcademicYear("2026-2027");courses.save(course);
        };
    }
}
