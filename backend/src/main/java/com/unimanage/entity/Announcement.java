package com.unimanage.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="announcements")
public class Announcement {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String title;
    @Column(nullable=false, length=4000) private String content;
    @Enumerated(EnumType.STRING) @Column(name="target_role", length=20) private Role targetRole;
    @ManyToOne @JoinColumn(name="department_id") private Department department;
    @Column(name="published_at") private Instant publishedAt=Instant.now();
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Status status=Status.ACTIVE;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
    public String getContent(){return content;} public void setContent(String content){this.content=content;}
    public Role getTargetRole(){return targetRole;} public void setTargetRole(Role targetRole){this.targetRole=targetRole;}
    public Department getDepartment(){return department;} public void setDepartment(Department department){this.department=department;}
    public Instant getPublishedAt(){return publishedAt;} public void setPublishedAt(Instant publishedAt){this.publishedAt=publishedAt;}
    public Status getStatus(){return status;} public void setStatus(Status status){this.status=status;}
}
