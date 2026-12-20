package com.anyonecanbank.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="ledger_entries")
public class LedgerEntry {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="payment_id") private Payment payment;
 @ManyToOne(optional=false) @JoinColumn(name="account_id") private BankAccount account;
 @Column(nullable=false,length=8) private String entryType;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 public LedgerEntry(){} public LedgerEntry(Payment p,BankAccount a,String type,BigDecimal amount){this.payment=p;this.account=a;this.entryType=type;this.amount=amount;}
 public Long getId(){return id;} public Payment getPayment(){return payment;} public BankAccount getAccount(){return account;}
 public String getEntryType(){return entryType;} public BigDecimal getAmount(){return amount;} public Instant getCreatedAt(){return createdAt;}
}
