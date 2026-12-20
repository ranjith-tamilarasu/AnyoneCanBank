package com.anyonecanbank.controller;
import com.anyonecanbank.dto.ApiDtos.*;
import com.anyonecanbank.model.AppUser;
import com.anyonecanbank.repo.UserRepository;
import com.anyonecanbank.security.CurrentUser;
import com.anyonecanbank.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final AuthService auth;private final CurrentUser current;
 public AuthController(AuthService a,CurrentUser c){auth=a;current=c;}
 @PostMapping("/login") public LoginResponse login(@Valid @RequestBody LoginRequest r){return auth.login(r);}
 @GetMapping("/me") public Map<String,Object> me(Authentication a){AppUser u=current.get(a);return Map.of("username",u.getUsername(),"role",u.getRoles().stream().anyMatch(r->r.name().equals("ADMIN"))?"ADMIN":"CUSTOMER","displayName",u.getCustomer()==null?u.getUsername():u.getCustomer().getFirstName()+" "+u.getCustomer().getLastName());}
 @PostMapping("/logout") public Map<String,String> logout(){return Map.of("message","Signed out. Clear the client token.");}
}
