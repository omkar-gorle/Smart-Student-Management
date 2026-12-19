package com.unimanage.entity;

import jakarta.persistence.*;

@Entity @Table(name="courses")
public class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="course_code", nullable=false, unique=true, length=20) private String code;
    @Column(name="course_name", nullable=false, length=150) private String name;
    @Column(length=1000) private String description;
    @Column(nullable=false) private Integer credits=3;
    @ManyToOne(optional=false) @JoinColumn(name="department_id") private Department department;
    private Integer semester=1;
    @Column(name="academic_year", length=20) private String academicYear="2026-2027";
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private Status status=Status.ACTIVE;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getCode(){return code;} public void setCode(String code){this.code=code;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
    public Integer getCredits(){return credits;} public void setCredits(Integer credits){this.credits=credits;}
    public Department getDepartment(){return department;} public void setDepartment(Department department){this.department=department;}
    public Integer getSemester(){return semester;} public void setSemester(Integer semester){this.semester=semester;}
    public String getAcademicYear(){return academicYear;} public void setAcademicYear(String academicYear){this.academicYear=academicYear;}
    public Status getStatus(){return status;} public void setStatus(Status status){this.status=status;}
}
