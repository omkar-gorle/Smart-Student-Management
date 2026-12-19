package com.unimanage.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="notifications")
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="user_account_id") private UserAccount user;
    @Column(nullable=false) private String title;
    @Column(nullable=false, length=2000) private String message;
    @Column(name="notification_type") private String type="GENERAL";
    @Column(name="is_read", nullable=false) private boolean read;
    @Column(name="created_at", nullable=false) private Instant createdAt=Instant.now();
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public UserAccount getUser(){return user;} public void setUser(UserAccount user){this.user=user;}
    public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
    public String getMessage(){return message;} public void setMessage(String message){this.message=message;}
    public String getType(){return type;} public void setType(String type){this.type=type;}
    public boolean isRead(){return read;} public void setRead(boolean read){this.read=read;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant createdAt){this.createdAt=createdAt;}
}
