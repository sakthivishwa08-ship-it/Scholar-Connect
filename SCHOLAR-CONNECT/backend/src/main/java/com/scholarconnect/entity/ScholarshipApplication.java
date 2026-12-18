package com.scholarconnect.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="applications", uniqueConstraints=@UniqueConstraint(columnNames={"student_email","scholarship_id"}))
public class ScholarshipApplication {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="student_email", nullable=false) private String studentEmail;
    @Column(name="scholarship_id", nullable=false) private Long scholarshipId;
    private String status;
    @Column(length=2000) private String submittedDataJson;
    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;

    @PrePersist void created(){ appliedAt=LocalDateTime.now(); updatedAt=appliedAt; if(status==null) status="Submitted"; }
    @PreUpdate void updated(){ updatedAt=LocalDateTime.now(); }

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getStudentEmail(){return studentEmail;} public void setStudentEmail(String studentEmail){this.studentEmail=studentEmail;}
    public Long getScholarshipId(){return scholarshipId;} public void setScholarshipId(Long scholarshipId){this.scholarshipId=scholarshipId;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public String getSubmittedDataJson(){return submittedDataJson;} public void setSubmittedDataJson(String submittedDataJson){this.submittedDataJson=submittedDataJson;}
    public LocalDateTime getAppliedAt(){return appliedAt;} public void setAppliedAt(LocalDateTime appliedAt){this.appliedAt=appliedAt;}
}
