package com.unimanage.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name="enrollments")
public class Enrollment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="student_id") private Student student;
    @ManyToOne(optional=false) @JoinColumn(name="course_id") private Course course;
    @Column(name="academic_year", nullable=false, length=20) private String academicYear;
    @Column(nullable=false) private Integer semester;
    @Column(name="enrollment_date", nullable=false) private LocalDate enrollmentDate=LocalDate.now();
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private Status status=Status.ACTIVE;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Student getStudent(){return student;} public void setStudent(Student student){this.student=student;}
    public Course getCourse(){return course;} public void setCourse(Course course){this.course=course;}
    public String getAcademicYear(){return academicYear;} public void setAcademicYear(String academicYear){this.academicYear=academicYear;}
    public Integer getSemester(){return semester;} public void setSemester(Integer semester){this.semester=semester;}
    public LocalDate getEnrollmentDate(){return enrollmentDate;} public void setEnrollmentDate(LocalDate enrollmentDate){this.enrollmentDate=enrollmentDate;}
    public Status getStatus(){return status;} public void setStatus(Status status){this.status=status;}
}
