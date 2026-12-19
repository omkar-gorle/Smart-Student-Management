package com.unimanage.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="course_teacher_assignments",
 uniqueConstraints=@UniqueConstraint(name="uk_course_teacher", columnNames={"course_id","teacher_id"}))
public class CourseAssignment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="course_id") private Course course;
    @ManyToOne(optional=false) @JoinColumn(name="teacher_id") private Teacher teacher;
    @Column(name="assigned_at", nullable=false) private Instant assignedAt=Instant.now();
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Course getCourse(){return course;} public void setCourse(Course course){this.course=course;}
    public Teacher getTeacher(){return teacher;} public void setTeacher(Teacher teacher){this.teacher=teacher;}
    public Instant getAssignedAt(){return assignedAt;} public void setAssignedAt(Instant assignedAt){this.assignedAt=assignedAt;}
}
