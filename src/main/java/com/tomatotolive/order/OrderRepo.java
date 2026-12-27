package com.tomatotolive.order;

import com.tomatotolive.order.OrderModels.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OrderRepo extends JpaRepository<Order, Long> {

    Optional<Order> findByIdempotencyKey(String key);
}