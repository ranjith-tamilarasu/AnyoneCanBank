package com.anyonecanbank.service;
import com.anyonecanbank.model.AuditLog;
import com.anyonecanbank.repo.AuditRepository;
import org.springframework.stereotype.Service;
@Service public class AuditService {
 private final AuditRepository repo; public AuditService(AuditRepository repo){this.repo=repo;}
 public void record(String actor,String action,String detail){repo.save(new AuditLog(actor,action,detail));}
}
