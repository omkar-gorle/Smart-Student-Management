package com.unimanage.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name="attendance")
public class Attendance {
    public enum AttendanceStatus { PRESENT, ABSENT, LATE, EXCUSED }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="student_id") private Student student;
    @ManyToOne(optional=false) @JoinColumn(name="course_id") private Course course;
    @ManyToOne(optional=false) @JoinColumn(name="marked_by_teacher_id") private Teacher markedBy;
    @Column(name="attendance_date", nullable=false) private LocalDate attendanceDate;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private AttendanceStatus status;
    private String remarks;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Student getStudent(){return student;} public void setStudent(Student student){this.student=student;}
    public Course getCourse(){return course;} public void setCourse(Course course){this.course=course;}
    public Teacher getMarkedBy(){return markedBy;} public void setMarkedBy(Teacher markedBy){this.markedBy=markedBy;}
    public LocalDate getAttendanceDate(){return attendanceDate;} public void setAttendanceDate(LocalDate attendanceDate){this.attendanceDate=attendanceDate;}
    public AttendanceStatus getStatus(){return status;} public void setStatus(AttendanceStatus status){this.status=status;}
    public String getRemarks(){return remarks;} public void setRemarks(String remarks){this.remarks=remarks;}
}
