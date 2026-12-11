package com.bubbletea.repository;

import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {

    boolean existsByCustomerId(long customerId);

    List<Order> findByStatus(OrderStatus status);

    List<Order> findByCustomerIdOrderByIdDesc(long customerId);

    long countByStatus(OrderStatus status);

    @Query("select coalesce(sum(o.totalFen), 0) from Order o where o.status = :status")
    long sumTotalFenByStatus(@Param("status") OrderStatus status);
}
