package com.iam.platform.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "lessons")
public class Lesson {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name="course_id",nullable=false) private Course course;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name="group_id",nullable=false) private StudentGroup group;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name="teacher_id",nullable=false) private User teacher;
    @Column(name="starts_at",nullable=false) private OffsetDateTime startsAt;
    @Column(name="ends_at",nullable=false) private OffsetDateTime endsAt;
    @Column(length=100) private String room;
    @Column(nullable=false,length=30) private String status="PLANNED";
    @Column(name="created_at",nullable=false) private OffsetDateTime createdAt;
    public Lesson() {}
    @PrePersist void onCreate(){ if(createdAt==null) createdAt=OffsetDateTime.now(); }
    public Long getId(){return id;} public Course getCourse(){return course;} public StudentGroup getGroup(){return group;} public User getTeacher(){return teacher;}
    public OffsetDateTime getStartsAt(){return startsAt;} public OffsetDateTime getEndsAt(){return endsAt;} public String getRoom(){return room;} public String getStatus(){return status;} public OffsetDateTime getCreatedAt(){return createdAt;}
    public void setCourse(Course course){this.course=course;} public void setGroup(StudentGroup group){this.group=group;} public void setTeacher(User teacher){this.teacher=teacher;}
    public void setStartsAt(OffsetDateTime startsAt){this.startsAt=startsAt;} public void setEndsAt(OffsetDateTime endsAt){this.endsAt=endsAt;} public void setRoom(String room){this.room=room;} public void setStatus(String status){this.status=status;}
}
