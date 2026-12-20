package com.anyonecanbank.security;
import com.anyonecanbank.model.AppUser;
import com.anyonecanbank.repo.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
@Component
public class CurrentUser {
 private final UserRepository users;
 public CurrentUser(UserRepository users){this.users=users;}
 public AppUser get(Authentication a){return users.findByUsernameIgnoreCase(a.getName()).orElseThrow();}
 public boolean isAdmin(AppUser u){return u.getRoles().stream().anyMatch(r->r.name().equals("ADMIN"));}
}
