package com.bubbletea;

import com.bubbletea.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    boolean existsByCustomerId(long customerId);
}
