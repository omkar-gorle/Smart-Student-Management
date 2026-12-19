package com.unimanage.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;

public class CommonDtos {
    public record DepartmentRequest(@NotBlank @Size(max=20) String code, @NotBlank @Size(max=120) String name, @Size(max=500) String description) {}
    public record DepartmentResponse(Long id, String code, String name, String description, String status) {}
    public record StudentRequest(@NotBlank String registrationNumber, @NotBlank String firstName, @NotBlank String lastName,
        @Email @NotBlank String email, String phone, LocalDate dateOfBirth, @NotNull Long departmentId, Integer currentSemester,
        @NotBlank @Size(min=12,max=128) String password) {}
    public record StudentResponse(Long id, String registrationNumber, String firstName, String lastName, String email,
        String phone, LocalDate dateOfBirth, Long departmentId, String departmentName, Integer currentSemester, String status, Long userAccountId) {}
    public record TeacherRequest(@NotBlank String employeeId, @NotBlank String firstName, @NotBlank String lastName,
        @Email @NotBlank String email, String phone, @NotNull Long departmentId, String designation,
        @NotBlank @Size(min=12,max=128) String password) {}
    public record TeacherResponse(Long id, String employeeId, String firstName, String lastName, String email,
        String phone, Long departmentId, String departmentName, String designation, String status, Long userAccountId) {}
    public record CourseRequest(@NotBlank String code, @NotBlank String name, String description, @NotNull @Positive Integer credits,
        @NotNull Long departmentId, @NotNull Integer semester, String academicYear) {}
    public record CourseResponse(Long id, String code, String name, String description, Integer credits, Long departmentId,
        String departmentName, Integer semester, String academicYear, String status) {}
    public record IdRequest(@NotNull Long id) {}
    public record EnrollmentRequest(@NotNull Long studentId, @NotNull Long courseId, @NotBlank String academicYear, @NotNull Integer semester) {}
    public record AttendanceRequest(@NotNull Long studentId, @NotNull Long courseId, @NotNull LocalDate attendanceDate,
        @NotBlank String status, String remarks) {}
    public record ExaminationRequest(@NotNull Long courseId, @NotBlank String name, String type, @NotNull @Positive Integer maximumMarks,
        LocalDate examinationDate, String academicYear, Integer semester) {}
    public record ResultRequest(@NotNull Long examinationId, @NotNull Long studentId, @NotNull BigDecimal marksObtained) {}
    public record AnnouncementRequest(@NotBlank String title, @NotBlank String content, String targetRole, Long departmentId) {}
}
