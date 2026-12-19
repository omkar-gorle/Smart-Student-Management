package com.unimanage.entity;

import jakarta.persistence.*;

@Entity @Table(name="departments")
public class Department {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="department_code", nullable=false, unique=true, length=20) private String code;
    @Column(name="department_name", nullable=false, length=120) private String name;
    @Column(length=500) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private Status status=Status.ACTIVE;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getCode(){return code;} public void setCode(String code){this.code=code;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
    public Status getStatus(){return status;} public void setStatus(Status status){this.status=status;}
}
