package com.unimanage.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name="students")
public class Student {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="registration_number", nullable=false, unique=true, length=30) private String registrationNumber;
    @Column(name="first_name", nullable=false, length=80) private String firstName;
    @Column(name="last_name", nullable=false, length=80) private String lastName;
    @Column(nullable=false, unique=true, length=180) private String email;
    private String phone;
    @Column(name="date_of_birth") private LocalDate dateOfBirth;
    @ManyToOne(optional=false) @JoinColumn(name="department_id") private Department department;
    @Column(name="admission_date") private LocalDate admissionDate=LocalDate.now();
    @Column(name="current_semester") private Integer currentSemester=1;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private Status status=Status.ACTIVE;
    @OneToOne @JoinColumn(name="user_account_id", unique=true) private UserAccount userAccount;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getRegistrationNumber(){return registrationNumber;} public void setRegistrationNumber(String registrationNumber){this.registrationNumber=registrationNumber;}
    public String getFirstName(){return firstName;} public void setFirstName(String firstName){this.firstName=firstName;}
    public String getLastName(){return lastName;} public void setLastName(String lastName){this.lastName=lastName;}
    public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
    public String getPhone(){return phone;} public void setPhone(String phone){this.phone=phone;}
    public LocalDate getDateOfBirth(){return dateOfBirth;} public void setDateOfBirth(LocalDate dateOfBirth){this.dateOfBirth=dateOfBirth;}
    public Department getDepartment(){return department;} public void setDepartment(Department department){this.department=department;}
    public LocalDate getAdmissionDate(){return admissionDate;} public void setAdmissionDate(LocalDate admissionDate){this.admissionDate=admissionDate;}
    public Integer getCurrentSemester(){return currentSemester;} public void setCurrentSemester(Integer currentSemester){this.currentSemester=currentSemester;}
    public Status getStatus(){return status;} public void setStatus(Status status){this.status=status;}
    public UserAccount getUserAccount(){return userAccount;} public void setUserAccount(UserAccount userAccount){this.userAccount=userAccount;}
}
