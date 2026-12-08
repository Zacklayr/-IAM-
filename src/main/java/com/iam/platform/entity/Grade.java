package com.iam.platform.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity @Table(name="grades")
public class Grade {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="student_id",nullable=false) private User student;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="course_id",nullable=false) private Course course;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="teacher_id",nullable=false) private User teacher;
    @Column(name="grade_value",nullable=false,precision=5,scale=2) private BigDecimal value;
    @Column(length=500) private String reason;
    @Column(name="created_at",nullable=false) private OffsetDateTime createdAt;
    public Grade(){}
    @PrePersist void onCreate(){if(createdAt==null)createdAt=OffsetDateTime.now();}
    public Long getId(){return id;} public User getStudent(){return student;} public Course getCourse(){return course;} public User getTeacher(){return teacher;} public BigDecimal getValue(){return value;} public String getReason(){return reason;} public OffsetDateTime getCreatedAt(){return createdAt;}
    public void setStudent(User student){this.student=student;} public void setCourse(Course course){this.course=course;} public void setTeacher(User teacher){this.teacher=teacher;} public void setValue(BigDecimal value){this.value=value;} public void setReason(String reason){this.reason=reason;}
}
