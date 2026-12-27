package com.tomatotolive.order;
import com.tomatotolive.order.OrderModels.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/orders")
public class OrderController {
 private final OrderService service; public OrderController(OrderService service){this.service=service;}
 @PostMapping
 public ResponseEntity<OrderResponse> create(
         @Valid @RequestBody CreateRequest r,
         @RequestHeader("Idempotency-Key") String key,
         Authentication a) {
  System.out.println("ORDER CONTROLLER REACHED");
  System.out.println("CUSTOMER: " + a.getName());
  return ResponseEntity.status(201)
          .body(service.create(r, key, a.getName()));
 }
 //@PostMapping @PreAuthorize("hasRole('CUSTOMER')") public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateRequest r,@RequestHeader("Idempotency-Key") String key,Authentication a){return ResponseEntity.status(201).body(service.create(r,key,a.getName()));}
 @GetMapping("/{id}")
 public OrderResponse get(@PathVariable long id, Authentication a) {

  System.out.println("GET ORDER CONTROLLER REACHED");
  System.out.println("CUSTOMER: " + a.getName());

  return service.get(id, a.getName());
 }
 //@GetMapping("/{id}") public OrderResponse get(@PathVariable long id,Authentication a){return service.get(id,a.getName());}
 @PatchMapping("/{id}/status") @PreAuthorize("hasAnyRole('RESTAURANT','RIDER','ADMIN')") public OrderResponse status(@PathVariable long id,@Valid @RequestBody StatusRequest r){return service.status(id,r.status);}
}
