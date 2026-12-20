package com.anyonecanbank.security;
import com.anyonecanbank.repo.UserRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
 private final JwtService jwt; private final UserRepository users;
 public JwtAuthFilter(JwtService jwt,UserRepository users){this.jwt=jwt;this.users=users;}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  String h=req.getHeader("Authorization");
  if(h!=null&&h.startsWith("Bearer ")){
   try{
    String username=jwt.username(h.substring(7));
    var user=users.findByUsernameIgnoreCase(username).orElse(null);
    if(user!=null&&user.isEnabled()){
     var authorities=user.getRoles().stream().map(r->new SimpleGrantedAuthority("ROLE_"+r.name())).toList();
     var auth=new UsernamePasswordAuthenticationToken(user.getUsername(),null,authorities);
     SecurityContextHolder.getContext().setAuthentication(auth);
    }
   }catch(Exception ignored){SecurityContextHolder.clearContext();}
  }
  chain.doFilter(req,res);
 }
}
