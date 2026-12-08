package com.iam.platform.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity @Table(name="submissions")
public class Submission {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="assignment_id",nullable=false) private Assignment assignment;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="student_id",nullable=false) private User student;
    @Column(columnDefinition="TEXT") private String content;
    @Column(name="file_name",length=255) private String fileName;
    @Column(nullable=false,length=30) private String status="SUBMITTED";
    @Column(name="submitted_at",nullable=false) private OffsetDateTime submittedAt;
    public Submission(){}
    @PrePersist void onCreate(){if(submittedAt==null)submittedAt=OffsetDateTime.now();}
    public Long getId(){return id;} public Assignment getAssignment(){return assignment;} public User getStudent(){return student;} public String getContent(){return content;} public String getFileName(){return fileName;} public String getStatus(){return status;} public OffsetDateTime getSubmittedAt(){return submittedAt;}
    public void setAssignment(Assignment assignment){this.assignment=assignment;} public void setStudent(User student){this.student=student;} public void setContent(String content){this.content=content;} public void setFileName(String fileName){this.fileName=fileName;} public void setStatus(String status){this.status=status;}
}
