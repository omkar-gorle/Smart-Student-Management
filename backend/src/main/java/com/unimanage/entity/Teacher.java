package com.unimanage.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name="teachers")
public class Teacher {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="employee_id", nullable=false, unique=true, length=30) private String employeeId;
    @Column(name="first_name", nullable=false, length=80) private String firstName;
    @Column(name="last_name", nullable=false, length=80) private String lastName;
    @Column(nullable=false, unique=true, length=180) private String email;
    private String phone;
    @ManyToOne(optional=false) @JoinColumn(name="department_id") private Department department;
    private String designation;
    @Column(name="joining_date") private LocalDate joiningDate=LocalDate.now();
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private Status status=Status.ACTIVE;
    @OneToOne @JoinColumn(name="user_account_id", unique=true) private UserAccount userAccount;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getEmployeeId(){return employeeId;} public void setEmployeeId(String employeeId){this.employeeId=employeeId;}
    public String getFirstName(){return firstName;} public void setFirstName(String firstName){this.firstName=firstName;}
    public String getLastName(){return lastName;} public void setLastName(String lastName){this.lastName=lastName;}
    public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
    public String getPhone(){return phone;} public void setPhone(String phone){this.phone=phone;}
    public Department getDepartment(){return department;} public void setDepartment(Department department){this.department=department;}
    public String getDesignation(){return designation;} public void setDesignation(String designation){this.designation=designation;}
    public LocalDate getJoiningDate(){return joiningDate;} public void setJoiningDate(LocalDate joiningDate){this.joiningDate=joiningDate;}
    public Status getStatus(){return status;} public void setStatus(Status status){this.status=status;}
    public UserAccount getUserAccount(){return userAccount;} public void setUserAccount(UserAccount userAccount){this.userAccount=userAccount;}
}
