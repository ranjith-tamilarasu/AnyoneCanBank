package com.anyonecanbank.controller;
import com.anyonecanbank.model.AuditLog;
import com.anyonecanbank.repo.AuditRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/audit-logs")
public class AuditController {
 private final AuditRepository repo;public AuditController(AuditRepository r){repo=r;}
 @GetMapping public List<AuditLog> all(){return repo.findTop200ByOrderByCreatedAtDesc();}
}
