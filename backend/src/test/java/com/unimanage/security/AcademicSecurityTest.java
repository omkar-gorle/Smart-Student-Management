package com.unimanage.security;

import com.unimanage.dto.CommonDtos.ExaminationRequest;
import com.unimanage.dto.CommonDtos.ResultRequest;
import com.unimanage.entity.*;
import com.unimanage.exception.ApiException;
import com.unimanage.repository.*;
import com.unimanage.service.AcademicService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AcademicSecurityTest {
    @Mock DepartmentRepository departments;
    @Mock StudentRepository students;
    @Mock TeacherRepository teachers;
    @Mock CourseRepository courses;
    @Mock CourseAssignmentRepository assignments;
    @Mock EnrollmentRepository enrollments;
    @Mock AttendanceRepository attendance;
    @Mock ExaminationRepository examinations;
    @Mock ResultRepository results;
    @Mock AnnouncementRepository announcements;
    @Mock NotificationRepository notifications;
    @Mock UserAccountRepository users;
    @Mock PasswordEncoder passwords;

    private AcademicService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new AcademicService(departments, students, teachers, courses, assignments, enrollments,
            attendance, examinations, results, announcements, notifications, users, passwords);
    }

    @Test
    void teacherCannotCreateExaminationForUnassignedCourse() {
        var course = new Course();
        course.setId(2L);
        var user = new UserAccount();
        user.setId(10L);
        var teacher = new Teacher();
        teacher.setId(20L);

        when(courses.findById(2L)).thenReturn(Optional.of(course));
        when(users.findByUsername("teacher")).thenReturn(Optional.of(user));
        when(teachers.findByUserAccountId(10L)).thenReturn(Optional.of(teacher));
        when(assignments.findByCourseIdAndTeacherId(2L, 20L)).thenReturn(Optional.empty());

        var request = new ExaminationRequest(2L, "Midterm", "MIDTERM", 100, null, "2026-2027", 1);
        var exception = assertThrows(ApiException.class,
            () -> service.examination(request, "teacher"));
        assertEquals(403, exception.getStatus());
    }

    @Test
    void teacherCannotEnterResultForUnassignedExamination() {
        var course = new Course();
        course.setId(2L);
        var examination = new Examination();
        examination.setId(3L);
        examination.setCourse(course);
        var user = new UserAccount();
        user.setId(10L);
        var teacher = new Teacher();
        teacher.setId(20L);

        when(examinations.findById(3L)).thenReturn(Optional.of(examination));
        when(users.findByUsername("teacher")).thenReturn(Optional.of(user));
        when(teachers.findByUserAccountId(10L)).thenReturn(Optional.of(teacher));
        when(assignments.findByCourseIdAndTeacherId(2L, 20L)).thenReturn(Optional.empty());

        var request = new ResultRequest(3L, 30L, BigDecimal.valueOf(88));
        var exception = assertThrows(ApiException.class,
            () -> service.result(request, "teacher"));
        assertEquals(403, exception.getStatus());
    }

    @Test
    void unpublishedResultsAreExcludedFromStudentResults() {
        var draft = new Result();
        draft.setId(1L);
        draft.setPublicationStatus("DRAFT");
        draft.setGrade("A");
        draft.setGradePoints(BigDecimal.valueOf(9));
        draft.setMarksObtained(BigDecimal.valueOf(80));
        draft.setExamination(new Examination() {{ setName("Draft exam"); }});

        var published = new Result();
        published.setId(2L);
        published.setPublicationStatus("PUBLISHED");
        published.setGrade("A");
        published.setGradePoints(BigDecimal.valueOf(9));
        published.setMarksObtained(BigDecimal.valueOf(85));
        published.setExamination(new Examination() {{ setName("Published exam"); }});

        when(results.findByStudentId(30L)).thenReturn(List.of(draft, published));

        var visible = service.publishedResultsForStudent(30L);
        assertEquals(1, visible.size());
        assertEquals("Published exam", visible.get(0).get("examination"));
    }

    @Test
    void teacherCannotUpdateOrDeleteUnassignedExamination() {
        var course = new Course();
        course.setId(2L);
        var examination = new Examination();
        examination.setId(3L);
        examination.setCourse(course);
        var user = new UserAccount();
        user.setId(10L);
        var teacher = new Teacher();
        teacher.setId(20L);

        when(examinations.findById(3L)).thenReturn(Optional.of(examination));
        when(users.findByUsername("teacher")).thenReturn(Optional.of(user));
        when(teachers.findByUserAccountId(10L)).thenReturn(Optional.of(teacher));
        when(assignments.findByCourseIdAndTeacherId(2L, 20L)).thenReturn(Optional.empty());

        var request = new ExaminationRequest(2L, "Updated", "MIDTERM", 100, null, "2026-2027", 1);
        assertEquals(403, assertThrows(ApiException.class,
            () -> service.updateExamination(3L, request, "teacher")).getStatus());
        assertEquals(403, assertThrows(ApiException.class,
            () -> service.deleteExamination(3L, "teacher")).getStatus());
    }

    @Test
    void teacherCannotUpdateOrDeleteUnassignedResult() {
        var course = new Course();
        course.setId(2L);
        var examination = new Examination();
        examination.setId(3L);
        examination.setCourse(course);
        var result = new Result();
        result.setId(4L);
        result.setExamination(examination);
        result.setPublicationStatus("DRAFT");
        var user = new UserAccount();
        user.setId(10L);
        var teacher = new Teacher();
        teacher.setId(20L);

        when(results.findById(4L)).thenReturn(Optional.of(result));
        when(users.findByUsername("teacher")).thenReturn(Optional.of(user));
        when(teachers.findByUserAccountId(10L)).thenReturn(Optional.of(teacher));
        when(assignments.findByCourseIdAndTeacherId(2L, 20L)).thenReturn(Optional.empty());

        var request = new ResultRequest(3L, 30L, BigDecimal.valueOf(88));
        assertEquals(403, assertThrows(ApiException.class,
            () -> service.updateResult(4L, request, "teacher")).getStatus());
        assertEquals(403, assertThrows(ApiException.class,
            () -> service.deleteResult(4L, "teacher")).getStatus());
    }
}
