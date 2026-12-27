package com.tomatotolive.auth;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;
public final class AuthModels {
 private AuthModels(){}
 public enum Role { CUSTOMER, RESTAURANT, RIDER, ADMIN }
 @Entity @Table(name="users") public static class User {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @Column(nullable=false) public String name;
  @Column(nullable=false,unique=true) public String email;
  @Column(nullable=false) public String password;
  @Enumerated(EnumType.STRING) @Column(nullable=false) public Role role;
  public Instant createdAt;
  @PrePersist void created(){createdAt=Instant.now();}
  public User(){}
 }
 public static class RegisterRequest {
  @NotBlank public String name; @Email @NotBlank public String email; @Size(min=8) public String password;
 }
 public static class LoginRequest { @Email @NotBlank public String email; @NotBlank public String password; }
 public record AuthResponse(String message,String token,String email,String role){}
}
