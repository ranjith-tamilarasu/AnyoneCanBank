package com.anyonecanbank.service;
import com.anyonecanbank.dto.ApiDtos.*;
import com.anyonecanbank.model.*;
import com.anyonecanbank.repo.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.*;
import java.util.UUID;

@Service
public class BankingService {
 private final CustomerRepository customers; private final UserRepository users; private final AccountRepository accounts;
 private final PaymentRepository payments; private final LedgerRepository ledger; private final AuditService audit; private final PasswordEncoder encoder;
 public BankingService(CustomerRepository c,UserRepository u,AccountRepository a,PaymentRepository p,LedgerRepository l,AuditService audit,PasswordEncoder e){customers=c;users=u;accounts=a;payments=p;ledger=l;this.audit=audit;encoder=e;}
 @Transactional public Customer createCustomer(CustomerRequest r,String actor){
  if(customers.existsByEmailIgnoreCase(r.email()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");
  Customer c=new Customer();c.setFirstName(r.firstName());c.setLastName(r.lastName());c.setEmail(r.email());c.setPhone(r.phone());customers.save(c);
  if(r.createLogin()){
   if(r.loginUsername()==null||r.loginUsername().isBlank()||r.temporaryPassword()==null||r.temporaryPassword().length()<12)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Login username and a password of at least 12 characters are required");
   if(users.existsByUsernameIgnoreCase(r.loginUsername()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Username already exists");
   AppUser u=new AppUser();u.setUsername(r.loginUsername());u.setPasswordHash(encoder.encode(r.temporaryPassword()));u.setCustomer(c);u.setRoles(Set.of(Role.CUSTOMER));users.save(u);
  }
  audit.record(actor,"CUSTOMER_CREATED","Customer ID "+c.getId());return c;
 }
 @Transactional public Customer updateCustomer(Long id,CustomerUpdate r,String actor){
  Customer c=customers.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  c.setFirstName(r.firstName());c.setLastName(r.lastName());c.setEmail(r.email());c.setPhone(r.phone());audit.record(actor,"CUSTOMER_UPDATED","Customer ID "+id);return c;
 }
 @Transactional public void deleteCustomer(Long id,String actor){
  Customer c=customers.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  if(accounts.findByCustomerId(id).size()>0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Customer has accounts. Close/remove accounts before deleting the customer.");
  users.findAll().stream().filter(u->u.getCustomer()!=null&&u.getCustomer().getId().equals(id)).forEach(users::delete);
  customers.delete(c);audit.record(actor,"CUSTOMER_DELETED","Customer ID "+id);
 }
 @Transactional public BankAccount createAccount(AccountRequest r,String actor){
  Customer c=customers.findById(r.customerId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer not found"));
  BankAccount a=new BankAccount();a.setAccountNumber(r.accountNumber());a.setAccountType(r.accountType());a.setBalance(r.openingBalance());a.setCustomer(c);accounts.save(a);audit.record(actor,"ACCOUNT_OPENED","Account "+a.getAccountNumber());return a;
 }
 @Transactional public BankAccount updateAccount(Long id,AccountUpdate r,String actor){
  BankAccount a=accounts.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));a.setAccountType(r.accountType());a.setActive(r.active());audit.record(actor,"ACCOUNT_UPDATED","Account "+id);return a;
 }
 @Transactional public void deleteAccount(Long id,String actor){
  BankAccount a=accounts.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  if(a.getBalance().compareTo(BigDecimal.ZERO)!=0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Account balance must be zero before deletion");
  a.setActive(false);audit.record(actor,"ACCOUNT_CLOSED","Account "+id);
 }
 @Transactional public Payment transfer(PaymentRequest r,AppUser actor){
  if(r.sourceAccountId().equals(r.destinationAccountId()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Source and destination accounts must be different");
  Long low=Math.min(r.sourceAccountId(),r.destinationAccountId()),high=Math.max(r.sourceAccountId(),r.destinationAccountId());
  BankAccount first=accounts.findLockedById(low).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Account not found"));
  BankAccount second=accounts.findLockedById(high).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Account not found"));
  BankAccount source=first.getId().equals(r.sourceAccountId())?first:second;
  BankAccount dest=first.getId().equals(r.destinationAccountId())?first:second;
  if(!source.isActive()||!dest.isActive())throw new ResponseStatusException(HttpStatus.CONFLICT,"Both accounts must be active");
  if(!actor.getRoles().contains(Role.ADMIN)){
   if(actor.getCustomer()==null||!source.getCustomer().getId().equals(actor.getCustomer().getId())||!dest.getCustomer().getId().equals(actor.getCustomer().getId()))
    throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Customers can transfer only between their own accounts");
  }
  if(r.amount().compareTo(BigDecimal.ZERO)<=0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Amount must be positive");
  if(source.getBalance().compareTo(r.amount())<0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Insufficient funds");
  source.setBalance(source.getBalance().subtract(r.amount()));dest.setBalance(dest.getBalance().add(r.amount()));
  Payment p=new Payment();p.setReference("ACB-"+UUID.randomUUID().toString().substring(0,12).toUpperCase());p.setSourceAccount(source);p.setDestinationAccount(dest);p.setAmount(r.amount());p.setDescription(r.description());payments.save(p);
  ledger.save(new LedgerEntry(p,source,"DEBIT",r.amount()));ledger.save(new LedgerEntry(p,dest,"CREDIT",r.amount()));
  audit.record(actor.getUsername(),"PAYMENT_COMPLETED",p.getReference());return p;
 }
}
