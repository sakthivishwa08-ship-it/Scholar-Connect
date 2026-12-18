package com.scholarconnect.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="saved_scholarships", uniqueConstraints=@UniqueConstraint(columnNames={"student_email","scholarship_id"}))
public class SavedScholarship {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="student_email", nullable=false) private String studentEmail;
    @Column(name="scholarship_id", nullable=false) private Long scholarshipId;
    private LocalDateTime savedAt;

    @PrePersist void created(){ savedAt=LocalDateTime.now(); }

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getStudentEmail(){return studentEmail;} public void setStudentEmail(String studentEmail){this.studentEmail=studentEmail;}
    public Long getScholarshipId(){return scholarshipId;} public void setScholarshipId(Long scholarshipId){this.scholarshipId=scholarshipId;}
}
