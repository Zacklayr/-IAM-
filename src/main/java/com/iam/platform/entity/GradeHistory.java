package com.iam.platform.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity @Table(name="grade_histories")
public class GradeHistory {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="grade_id",nullable=false) private Grade grade;
    @Column(name="old_value",precision=5,scale=2) private BigDecimal oldValue;
    @Column(name="new_value",nullable=false,precision=5,scale=2) private BigDecimal newValue;
    @Column(nullable=false,length=500) private String reason;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="changed_by",nullable=false) private User changedBy;
    @Column(name="changed_at",nullable=false) private OffsetDateTime changedAt;
    public GradeHistory(){}
    @PrePersist void onCreate(){if(changedAt==null)changedAt=OffsetDateTime.now();}
    public Long getId(){return id;} public Grade getGrade(){return grade;} public BigDecimal getOldValue(){return oldValue;} public BigDecimal getNewValue(){return newValue;} public String getReason(){return reason;} public User getChangedBy(){return changedBy;} public OffsetDateTime getChangedAt(){return changedAt;}
    public void setGrade(Grade grade){this.grade=grade;} public void setOldValue(BigDecimal oldValue){this.oldValue=oldValue;} public void setNewValue(BigDecimal newValue){this.newValue=newValue;} public void setReason(String reason){this.reason=reason;} public void setChangedBy(User changedBy){this.changedBy=changedBy;}
}
