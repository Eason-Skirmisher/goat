package com.bubbletea;

import com.bubbletea.dto.OrderResponse;
import com.bubbletea.model.Customer;
import com.bubbletea.model.Order;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final CustomerRepository customers;
    private final OrderRepository orders;

    public OrderService(CustomerRepository customers, OrderRepository orders) {
        this.customers = customers;
        this.orders = orders;
    }

    @Transactional
    public OrderResponse create(long customerId) {
        Customer customer = customers.findById(customerId)
                .orElseThrow(() -> new BadRequestException(
                        "UNKNOWN_CUSTOMER", "Customer " + customerId + " does not exist"));

        Order order = orders.save(new Order(customer));
        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getStatus(),
                List.of(),
                order.getSubtotalFen(),
                order.getDiscountFen(),
                order.getTotalFen(),
                order.getPromotion(),
                order.getCreatedAt());
    }
}
