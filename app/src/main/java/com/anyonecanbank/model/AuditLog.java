package com.anyonecanbank.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="audit_logs")
public class AuditLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=60) private String actor;
 @Column(nullable=false,length=80) private String action;
 @Column(length=500) private String detail;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 public AuditLog(){} public AuditLog(String actor,String action,String detail){this.actor=actor;this.action=action;this.detail=detail;}
 public Long getId(){return id;} public String getActor(){return actor;} public String getAction(){return action;} public String getDetail(){return detail;} public Instant getCreatedAt(){return createdAt;}
}
