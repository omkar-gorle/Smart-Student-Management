package com.unimanage.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity @Table(name="results")
public class Result {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="examination_id") private Examination examination;
    @ManyToOne(optional=false) @JoinColumn(name="student_id") private Student student;
    @Column(name="marks_obtained", nullable=false, precision=8, scale=2) private BigDecimal marksObtained;
    private String grade;
    @Column(name="grade_points", precision=4, scale=2) private BigDecimal gradePoints;
    @Column(name="publication_status", nullable=false, length=20) private String publicationStatus="DRAFT";
    @ManyToOne @JoinColumn(name="entered_by_teacher_id") private Teacher enteredBy;
    @Column(name="published_at") private Instant publishedAt;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Examination getExamination(){return examination;} public void setExamination(Examination examination){this.examination=examination;}
    public Student getStudent(){return student;} public void setStudent(Student student){this.student=student;}
    public BigDecimal getMarksObtained(){return marksObtained;} public void setMarksObtained(BigDecimal marksObtained){this.marksObtained=marksObtained;}
    public String getGrade(){return grade;} public void setGrade(String grade){this.grade=grade;}
    public BigDecimal getGradePoints(){return gradePoints;} public void setGradePoints(BigDecimal gradePoints){this.gradePoints=gradePoints;}
    public String getPublicationStatus(){return publicationStatus;} public void setPublicationStatus(String publicationStatus){this.publicationStatus=publicationStatus;}
    public Teacher getEnteredBy(){return enteredBy;} public void setEnteredBy(Teacher enteredBy){this.enteredBy=enteredBy;}
    public Instant getPublishedAt(){return publishedAt;} public void setPublishedAt(Instant publishedAt){this.publishedAt=publishedAt;}
}
