package com.anyonecanbank.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="payments")
public class Payment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=40) private String reference;
 @ManyToOne(optional=false) @JoinColumn(name="source_account_id") private BankAccount sourceAccount;
 @ManyToOne(optional=false) @JoinColumn(name="destination_account_id") private BankAccount destinationAccount;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
 @Column(length=200) private String description;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private PaymentStatus status=PaymentStatus.COMPLETED;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public String getReference(){return reference;} public void setReference(String v){reference=v;}
 public BankAccount getSourceAccount(){return sourceAccount;} public void setSourceAccount(BankAccount v){sourceAccount=v;}
 public BankAccount getDestinationAccount(){return destinationAccount;} public void setDestinationAccount(BankAccount v){destinationAccount=v;}
 public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public PaymentStatus getStatus(){return status;} public Instant getCreatedAt(){return createdAt;}
}
