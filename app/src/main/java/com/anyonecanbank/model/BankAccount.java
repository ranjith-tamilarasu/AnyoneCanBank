package com.anyonecanbank.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="bank_accounts")
public class BankAccount {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=24) private String accountNumber;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private AccountType accountType;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal balance=BigDecimal.ZERO;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="customer_id") private Customer customer;
 @Column(nullable=false) private boolean active=true;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public String getAccountNumber(){return accountNumber;} public void setAccountNumber(String v){accountNumber=v;}
 public AccountType getAccountType(){return accountType;} public void setAccountType(AccountType v){accountType=v;}
 public BigDecimal getBalance(){return balance;} public void setBalance(BigDecimal v){balance=v;}
 public Customer getCustomer(){return customer;} public void setCustomer(Customer v){customer=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
 public Instant getCreatedAt(){return createdAt;}
}
