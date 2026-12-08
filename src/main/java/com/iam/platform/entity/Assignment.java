package com.iam.platform.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity @Table(name="assignments")
public class Assignment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="course_id",nullable=false) private Course course;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="teacher_id",nullable=false) private User teacher;
    @Column(nullable=false,length=200) private String title;
    @Column(columnDefinition="TEXT") private String description;
    @Column(name="due_at",nullable=false) private OffsetDateTime dueAt;
    @Column(name="max_score",nullable=false) private Integer maxScore;
    @Column(name="file_name",length=255) private String fileName;
    @Column(nullable=false,length=30) private String status="PUBLISHED";
    @Column(name="created_at",nullable=false) private OffsetDateTime createdAt;
    public Assignment(){}
    @PrePersist void onCreate(){if(createdAt==null)createdAt=OffsetDateTime.now();}
    public Long getId(){return id;} public Course getCourse(){return course;} public User getTeacher(){return teacher;} public String getTitle(){return title;} public String getDescription(){return description;} public OffsetDateTime getDueAt(){return dueAt;} public Integer getMaxScore(){return maxScore;} public String getFileName(){return fileName;} public String getStatus(){return status;} public OffsetDateTime getCreatedAt(){return createdAt;}
    public void setCourse(Course course){this.course=course;} public void setTeacher(User teacher){this.teacher=teacher;} public void setTitle(String title){this.title=title;} public void setDescription(String description){this.description=description;} public void setDueAt(OffsetDateTime dueAt){this.dueAt=dueAt;} public void setMaxScore(Integer maxScore){this.maxScore=maxScore;} public void setFileName(String fileName){this.fileName=fileName;} public void setStatus(String status){this.status=status;}
}
