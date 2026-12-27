package com.tomatotolive.auth;
import com.tomatotolive.auth.AuthModels.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Locale;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepo users; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthController(UserRepo users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r){
  String email=r.email.trim().toLowerCase(Locale.ROOT); if(users.existsByEmail(email))return ResponseEntity.status(409).body(java.util.Map.of("message","Email already registered"));
  User u=new User();u.name=r.name.trim();u.email=email;u.password=encoder.encode(r.password);u.role=Role.CUSTOMER;users.save(u);
  return ResponseEntity.status(201).body(java.util.Map.of("id",u.id,"name",u.name,"email",u.email,"role",u.role));
 }
 @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest r){
  User u=users.findByEmail(r.email.trim().toLowerCase(Locale.ROOT)).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
  if(!encoder.matches(r.password,u.password))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
  return new AuthResponse("Login successful",jwt.generate(u.email,u.role.name()),u.email,u.role.name());
 }
}
