package com.anyonecanbank.controller;
import com.anyonecanbank.dto.ApiDtos.UserRequest;
import com.anyonecanbank.model.*;
import com.anyonecanbank.repo.*;
import com.anyonecanbank.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@RestController @RequestMapping("/api/users")
public class UserController {
 private final UserRepository users;private final CustomerRepository customers;private final PasswordEncoder encoder;private final AuditService audit;
 public UserController(UserRepository u,CustomerRepository c,PasswordEncoder e,AuditService a){users=u;customers=c;encoder=e;audit=a;}
 @GetMapping public List<Map<String,Object>> all(){return users.findAll().stream().map(this::view).toList();}
 @PostMapping public Map<String,Object> create(@Valid @RequestBody UserRequest r){
  if(users.existsByUsernameIgnoreCase(r.username()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Username already exists");
  Customer c=customers.findById(r.customerId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer not found"));
  if(users.findAll().stream().anyMatch(u->u.getCustomer()!=null&&u.getCustomer().getId().equals(c.getId())))throw new ResponseStatusException(HttpStatus.CONFLICT,"Customer already has a login");
  AppUser u=new AppUser();u.setUsername(r.username());u.setPasswordHash(encoder.encode(r.password()));u.setCustomer(c);u.setRoles(Set.of(Role.CUSTOMER));users.save(u);audit.record("ADMIN","USER_CREATED","User "+u.getUsername());return view(u);
 }
 @DeleteMapping("/{id}") public void delete(@PathVariable Long id){AppUser u=users.findById(id).orElseThrow();if(u.getRoles().contains(Role.ADMIN))throw new ResponseStatusException(HttpStatus.CONFLICT,"Admin users cannot be deleted here");users.delete(u);audit.record("ADMIN","USER_DELETED","User "+u.getUsername());}
 private Map<String,Object> view(AppUser u){return Map.of("id",u.getId(),"username",u.getUsername(),"role",u.getRoles().stream().map(Enum::name).toList(),"enabled",u.isEnabled(),"customerName",u.getCustomer()==null?"—":u.getCustomer().getFirstName()+" "+u.getCustomer().getLastName());}
}
