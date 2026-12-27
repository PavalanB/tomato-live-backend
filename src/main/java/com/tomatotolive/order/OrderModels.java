package com.tomatotolive.order;
import com.tomatotolive.auth.AuthModels.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;
public final class OrderModels {
 private OrderModels(){}
 public enum Status { PLACED, ACCEPTED, READY, PICKED_UP, DELIVERED, CANCELLED }
 @Entity @Table(name="orders",uniqueConstraints=@UniqueConstraint(columnNames="idempotency_key"))
 public static class Order {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name="customer_id") public User customer;
  @Column(nullable=false) public java.math.BigDecimal total;
  @Enumerated(EnumType.STRING) @Column(nullable=false) public Status status=Status.PLACED;
  @Column(name="idempotency_key",nullable=false,unique=true) public String idempotencyKey;
  public Instant createdAt; @PrePersist void created(){createdAt=Instant.now();}
 }
 public static class CreateRequest {
  @NotNull @DecimalMin("0.01") public java.math.BigDecimal total;
 }
 public static class StatusRequest { @NotNull public Status status; }
 public record OrderResponse(Long id,Status status,java.math.BigDecimal total){}
}
