package com.anyonecanbank.service;
import com.anyonecanbank.model.*;
import com.anyonecanbank.repo.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.Set;
@Component
public class BootstrapService implements CommandLineRunner {
 private final UserRepository users; private final PasswordEncoder encoder;
 @Value("${app.admin.username:}") String adminUsername;
 @Value("${app.admin.password:}") String adminPassword;
 public BootstrapService(UserRepository users,PasswordEncoder encoder){this.users=users;this.encoder=encoder;}
 @Override public void run(String... args){
  if(users.count()==0 && adminUsername!=null&&!adminUsername.isBlank()&&adminPassword!=null&&!adminPassword.isBlank()){
   if(adminPassword.length()<12) throw new IllegalStateException("ADMIN_PASSWORD must be at least 12 characters");
   AppUser u=new AppUser();u.setUsername(adminUsername.trim());u.setPasswordHash(encoder.encode(adminPassword));u.setRoles(Set.of(Role.ADMIN));users.save(u);
   System.out.println("AnyoneCanBank: initial administrator provisioned from environment.");
  }
 }
}
