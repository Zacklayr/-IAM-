package com.iam.platform.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity @Table(name="syllabi")
public class Syllabus {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="course_id",nullable=false) private Course course;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="group_id",nullable=false) private StudentGroup group;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="teacher_id",nullable=false) private User teacher;
    @Column(nullable=false,length=200) private String title;
    @Column(nullable=false,columnDefinition="TEXT") private String content;
    @Column(nullable=false,length=30) private String status="DRAFT";
    @Column(nullable=false) private Integer version=1;
    @Column(name="created_at",nullable=false) private OffsetDateTime createdAt;
    @Column(name="updated_at",nullable=false) private OffsetDateTime updatedAt;
    public Syllabus(){}
    @PrePersist void onCreate(){OffsetDateTime now=OffsetDateTime.now();createdAt=now;updatedAt=now;}
    @PreUpdate void onUpdate(){updatedAt=OffsetDateTime.now();version=version+1;}
    public Long getId(){return id;} public Course getCourse(){return course;} public StudentGroup getGroup(){return group;} public User getTeacher(){return teacher;} public String getTitle(){return title;} public String getContent(){return content;} public String getStatus(){return status;} public Integer getVersion(){return version;} public OffsetDateTime getCreatedAt(){return createdAt;} public OffsetDateTime getUpdatedAt(){return updatedAt;}
    public void setCourse(Course course){this.course=course;} public void setGroup(StudentGroup group){this.group=group;} public void setTeacher(User teacher){this.teacher=teacher;} public void setTitle(String title){this.title=title;} public void setContent(String content){this.content=content;} public void setStatus(String status){this.status=status;}
}
