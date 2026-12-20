package com.anyonecanbank.service;
import com.anyonecanbank.dto.ApiDtos.*;
import com.anyonecanbank.model.*;
import com.anyonecanbank.repo.UserRepository;
import com.anyonecanbank.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
@Service
public class AuthService {
 private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt; private final AuditService audit;
 @Value("${app.security.max-failed-logins:5}") int maxFails;
 @Value("${app.security.lock-minutes:15}") int lockMinutes;
 public AuthService(UserRepository u,PasswordEncoder e,JwtService j,AuditService a){users=u;encoder=e;jwt=j;audit=a;}
 public LoginResponse login(LoginRequest request){
  AppUser u=users.findByUsernameIgnoreCase(request.username()).orElse(null);
  if(u==null){audit.record(request.username(),"LOGIN_FAILED","Unknown username");throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid username or password");}
  if(!u.isEnabled()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Account is disabled");
  if(u.getLockedUntil()!=null&&u.getLockedUntil().isAfter(Instant.now())) throw new ResponseStatusException(HttpStatus.LOCKED,"Account temporarily locked. Try again later.");
  if(!encoder.matches(request.password(),u.getPasswordHash())){
   int attempts=u.getFailedLoginAttempts()+1;u.setFailedLoginAttempts(attempts);
   if(attempts>=maxFails){u.setLockedUntil(Instant.now().plusSeconds(lockMinutes*60L));u.setFailedLoginAttempts(0);}
   users.save(u);audit.record(u.getUsername(),"LOGIN_FAILED","Invalid password");
   throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid username or password");
  }
  u.setFailedLoginAttempts(0);u.setLockedUntil(null);users.save(u);audit.record(u.getUsername(),"LOGIN_SUCCESS","Successful login");
  String role=u.getRoles().stream().anyMatch(r->r==Role.ADMIN)?"ADMIN":"CUSTOMER";
  String display=u.getCustomer()==null?u.getUsername():u.getCustomer().getFirstName()+" "+u.getCustomer().getLastName();
  return new LoginResponse(jwt.generate(u),"Bearer",u.getUsername(),role,display);
 }
}
