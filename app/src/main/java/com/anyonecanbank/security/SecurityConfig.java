package com.anyonecanbank.security;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder(12);}
 @Bean SecurityFilterChain filterChain(HttpSecurity http,JwtAuthFilter jwt)throws Exception{
  return http.csrf(c->c.disable()).cors(Customizer.withDefaults())
   .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .formLogin(f->f.disable()).httpBasic(b->b.disable())
   .authorizeHttpRequests(a->a
    .requestMatchers("/api/auth/login","/actuator/health").permitAll()
    .requestMatchers("/api/users/**","/api/audit-logs/**").hasRole("ADMIN")
    .requestMatchers(HttpMethod.POST,"/api/customers").hasRole("ADMIN")
    .requestMatchers("/api/customers/**").hasRole("ADMIN")
    .requestMatchers("/api/accounts/mine","/api/transactions/mine").hasRole("CUSTOMER")
    .requestMatchers("/api/accounts/**").hasRole("ADMIN")
    .requestMatchers("/api/transactions/**").hasRole("ADMIN")
    .requestMatchers("/api/payments/**").hasAnyRole("ADMIN","CUSTOMER")
    .anyRequest().authenticated())
   .addFilterBefore(jwt,UsernamePasswordAuthenticationFilter.class).build();
 }
}
