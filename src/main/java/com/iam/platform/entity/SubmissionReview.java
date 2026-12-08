package com.iam.platform.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity @Table(name="submission_reviews")
public class SubmissionReview {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="submission_id",nullable=false,unique=true) private Submission submission;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="reviewer_id",nullable=false) private User reviewer;
    @Column(nullable=false) private Integer score;
    @Column(columnDefinition="TEXT") private String feedback;
    @Column(nullable=false,length=30) private String status;
    @Column(name="reviewed_at",nullable=false) private OffsetDateTime reviewedAt;
    public SubmissionReview(){}
    @PrePersist void onCreate(){if(reviewedAt==null)reviewedAt=OffsetDateTime.now();}
    public Long getId(){return id;} public Submission getSubmission(){return submission;} public User getReviewer(){return reviewer;} public Integer getScore(){return score;} public String getFeedback(){return feedback;} public String getStatus(){return status;} public OffsetDateTime getReviewedAt(){return reviewedAt;}
    public void setSubmission(Submission submission){this.submission=submission;} public void setReviewer(User reviewer){this.reviewer=reviewer;} public void setScore(Integer score){this.score=score;} public void setFeedback(String feedback){this.feedback=feedback;} public void setStatus(String status){this.status=status;}
}
