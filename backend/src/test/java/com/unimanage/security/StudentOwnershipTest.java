package com.unimanage.security;

import com.unimanage.controller.AcademicController;
import com.unimanage.entity.Student;
import com.unimanage.entity.UserAccount;
import com.unimanage.exception.ApiException;
import com.unimanage.repository.StudentRepository;
import com.unimanage.repository.TeacherRepository;
import com.unimanage.repository.UserAccountRepository;
import com.unimanage.service.AcademicService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doReturn;

class StudentOwnershipTest {
    private AcademicController controller(UserAccountRepository users, StudentRepository students) {
        return new AcademicController(mock(AcademicService.class), students, mock(TeacherRepository.class), users);
    }

    private Authentication studentAuthentication(String username) {
        var auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(username);
        doReturn(List.of(new SimpleGrantedAuthority("ROLE_STUDENT"))).when(auth).getAuthorities();
        return auth;
    }

    private Student ownStudent(UserAccountRepository users, StudentRepository students) {
        var user = new UserAccount();
        user.setId(10L);
        var student = new Student();
        student.setId(20L);
        when(users.findByUsername("student")).thenReturn(Optional.of(user));
        when(students.findByUserAccountId(10L)).thenReturn(Optional.of(student));
        return student;
    }

    @Test
    void studentCannotReadAnotherStudentsProfile() {
        var users = mock(UserAccountRepository.class);
        var students = mock(StudentRepository.class);
        ownStudent(users, students);
        var exception = assertThrows(ApiException.class,
            () -> controller(users, students).student(99L, studentAuthentication("student")));
        assertEquals(403, exception.getStatus());
    }

    @Test
    void studentCannotReadAnotherStudentsAttendance() {
        var users = mock(UserAccountRepository.class);
        var students = mock(StudentRepository.class);
        ownStudent(users, students);
        var exception = assertThrows(ApiException.class,
            () -> controller(users, students).studentAttendance(99L, studentAuthentication("student")));
        assertEquals(403, exception.getStatus());
    }

    @Test
    void studentCannotReadAnotherStudentsResults() {
        var users = mock(UserAccountRepository.class);
        var students = mock(StudentRepository.class);
        ownStudent(users, students);
        var exception = assertThrows(ApiException.class,
            () -> controller(users, students).studentResults(99L, studentAuthentication("student")));
        assertEquals(403, exception.getStatus());
    }
}
