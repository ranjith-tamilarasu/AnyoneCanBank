package com.anyonecanbank.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity @Table(name="app_users")
public class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=60) private String username;
 @Column(nullable=false) private String passwordHash;
 @Enumerated(EnumType.STRING) @ElementCollection(fetch=FetchType.EAGER)
 @CollectionTable(name="user_roles",joinColumns=@JoinColumn(name="user_id"))
 @Column(name="role",nullable=false) private Set<Role> roles=new HashSet<>();
 @OneToOne @JoinColumn(name="customer_id",unique=true) private Customer customer;
 @Column(nullable=false) private boolean enabled=true;
 @Column(nullable=false) private int failedLoginAttempts=0;
 private Instant lockedUntil;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public String getUsername(){return username;} public void setUsername(String v){username=v;}
 public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
 public Set<Role> getRoles(){return roles;} public void setRoles(Set<Role> v){roles=v;}
 public Customer getCustomer(){return customer;} public void setCustomer(Customer v){customer=v;}
 public boolean isEnabled(){return enabled;} public void setEnabled(boolean v){enabled=v;}
 public int getFailedLoginAttempts(){return failedLoginAttempts;} public void setFailedLoginAttempts(int v){failedLoginAttempts=v;}
 public Instant getLockedUntil(){return lockedUntil;} public void setLockedUntil(Instant v){lockedUntil=v;}
 public Instant getCreatedAt(){return createdAt;}
}
