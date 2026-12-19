package com.unimanage.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name="examinations")
public class Examination {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="course_id") private Course course;
    @Column(name="examination_name", nullable=false) private String name;
    @Column(name="examination_type") private String type;
    @Column(name="maximum_marks", nullable=false) private Integer maximumMarks;
    @Column(name="examination_date") private LocalDate examinationDate;
    @Column(name="academic_year") private String academicYear;
    private Integer semester;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Status status=Status.ACTIVE;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Course getCourse(){return course;} public void setCourse(Course course){this.course=course;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getType(){return type;} public void setType(String type){this.type=type;}
    public Integer getMaximumMarks(){return maximumMarks;} public void setMaximumMarks(Integer maximumMarks){this.maximumMarks=maximumMarks;}
    public LocalDate getExaminationDate(){return examinationDate;} public void setExaminationDate(LocalDate examinationDate){this.examinationDate=examinationDate;}
    public String getAcademicYear(){return academicYear;} public void setAcademicYear(String academicYear){this.academicYear=academicYear;}
    public Integer getSemester(){return semester;} public void setSemester(Integer semester){this.semester=semester;}
    public Status getStatus(){return status;} public void setStatus(Status status){this.status=status;}
}
