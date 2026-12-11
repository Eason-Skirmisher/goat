package com.bubbletea.service;

import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.NotFoundException;
import com.bubbletea.repository.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderQueryService {

    private final OrderRepository orders;

    public OrderQueryService(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll(OrderStatus status) {
        List<Order> found = status == null ? orders.findAll() : orders.findByStatus(status);
        return found.stream().map(OrderQueryService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(long id) {
        Order order = orders.findById(id)
                .orElseThrow(() -> new NotFoundException("UNKNOWN_ORDER", "No order with id " + id));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findByCustomer(long customerId) {
        return orders.findByCustomerIdOrderByIdDesc(customerId).stream()
                .map(OrderQueryService::toResponse)
                .toList();
    }

    private static OrderResponse toResponse(Order order) {
        List<CupResponse> cups = order.getCups().stream()
                .map(OrderQueryService::toCupResponse)
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getStatus(),
                cups,
                order.getSubtotalFen(),
                order.getDiscountFen(),
                order.getTotalFen(),
                order.getPromotion(),
                order.getCreatedAt().withNano(0));
    }

    private static CupResponse toCupResponse(Cup cup) {
        return new CupResponse(
                cup.getId(),
                cup.getDrink().getId(),
                cup.getDrink().getName(),
                cup.getSize(),
                cup.getIce(),
                cup.getToppings(),
                cup.getPriceFen());
    }
}
