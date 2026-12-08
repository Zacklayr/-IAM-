package com.iam.platform.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity @Table(name="attendances")
public class Attendance {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="lesson_id",nullable=false) private Lesson lesson;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="student_id",nullable=false) private User student;
    @Column(nullable=false,length=30) private String status;
    @Column(name="qr_token",length=255) private String qrToken;
    @Column(name="recorded_at",nullable=false) private OffsetDateTime recordedAt;
    public Attendance() {}
    @PrePersist void onCreate(){ if(recordedAt==null)recordedAt=OffsetDateTime.now(); }
    public Long getId(){return id;} public Lesson getLesson(){return lesson;} public User getStudent(){return student;} public String getStatus(){return status;} public String getQrToken(){return qrToken;} public OffsetDateTime getRecordedAt(){return recordedAt;}
    public void setLesson(Lesson lesson){this.lesson=lesson;} public void setStudent(User student){this.student=student;} public void setStatus(String status){this.status=status;} public void setQrToken(String qrToken){this.qrToken=qrToken;}
}
