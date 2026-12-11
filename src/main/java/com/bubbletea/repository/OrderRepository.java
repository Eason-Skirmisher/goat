package com.bubbletea.repository;

import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    boolean existsByCustomerId(long customerId);

    List<Order> findByStatus(OrderStatus status);

    List<Order> findByCustomerIdOrderByIdDesc(long customerId);
}
