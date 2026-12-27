package com.tomatotolive.order;

import com.tomatotolive.auth.AuthModels.*;
import com.tomatotolive.auth.UserRepo;
import com.tomatotolive.order.OrderModels.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@Service
public class OrderService {

 private final OrderRepo orders;
 private final UserRepo users;

 public OrderService(OrderRepo orders, UserRepo users) {
  this.orders = orders;
  this.users = users;
 }

 @Transactional
 public OrderResponse create(CreateRequest r, String key, String email) {

  System.out.println("ORDER SERVICE REACHED");
  System.out.println("EMAIL: " + email);
  System.out.println("IDEMPOTENCY KEY: " + key);

  if (key == null || key.isBlank()) {
   throw new ResponseStatusException(
           HttpStatus.BAD_REQUEST,
           "Idempotency-Key is required"
   );
  }

  var userOptional = users.findByEmail(email);

  System.out.println("CUSTOMER FOUND: " + userOptional.isPresent());
  System.out.println("CHECKING EXISTING ORDER...");
  User u = userOptional.orElseThrow(() ->
          new ResponseStatusException(
                  HttpStatus.UNAUTHORIZED,
                  "Customer not found: " + email
          )
  );

  var old = orders.findByIdempotencyKey(key);

  if (old.isPresent()) {
   Order o = old.get();

   if (!isSameRequest(o, email, r)) {
    throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Idempotency key reused with different request"
    );
   }

   return dto(o);
  }

  Order o = new Order();
  o.customer = u;
  o.total = r.total;
  o.idempotencyKey = key;

  try {
   System.out.println("SAVING NEW ORDER...");
   return dto(orders.saveAndFlush(o));

  } catch (org.springframework.dao.DataIntegrityViolationException e) {

   var existing = orders.findByIdempotencyKey(key)
           .orElseThrow(() -> e);

   if (!isSameRequest(existing, email, r)) {
    throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Idempotency key conflict"
    );
   }

   return dto(existing);
  }
 }

 private boolean isSameRequest(
         Order order,
         String email,
         CreateRequest request
 ) {
  return order.customer != null
          && order.customer.email != null
          && order.total != null
          && request.total != null
          && Objects.equals(order.customer.email, email)
          && order.total.compareTo(request.total) == 0;
 }

 @Transactional(readOnly = true)
 public OrderResponse get(long id, String email) {

  System.out.println("ORDER SERVICE GET REACHED");
  System.out.println("ORDER ID: " + id);
  System.out.println("CUSTOMER EMAIL: " + email);

  Order o = orders.findById(id)
          .orElseThrow(() -> new ResponseStatusException(
                  HttpStatus.NOT_FOUND,
                  "Order not found"
          ));

  System.out.println("ORDER FOUND: " + o.id);
  System.out.println("ORDER CUSTOMER: " +
          (o.customer != null ? o.customer.email : "NULL"));

  if (o.customer == null ||
          !Objects.equals(o.customer.email, email)) {
   throw new ResponseStatusException(HttpStatus.FORBIDDEN);
  }

  System.out.println("ORDER ACCESS VERIFIED");

  return dto(o);
 }
 @Transactional
 public OrderResponse status(long id, Status next) {

  Order o = orders.findById(id)
          .orElseThrow(() -> new ResponseStatusException(
                  HttpStatus.NOT_FOUND,
                  "Order not found"
          ));

  boolean valid = switch (o.status) {

   case PLACED ->
           next == Status.ACCEPTED || next == Status.CANCELLED;

   case ACCEPTED ->
           next == Status.READY || next == Status.CANCELLED;

   case READY ->
           next == Status.PICKED_UP;

   case PICKED_UP ->
           next == Status.DELIVERED;

   default -> false;
  };

  if (!valid) {
   throw new ResponseStatusException(
           HttpStatus.CONFLICT,
           "Invalid order status transition"
   );
  }

  o.status = next;

  return dto(o);
 }

 private OrderResponse dto(Order o) {
  return new OrderResponse(o.id, o.status, o.total);
 }
}