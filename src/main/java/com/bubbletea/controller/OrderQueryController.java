package com.bubbletea.controller;

import com.bubbletea.dto.OrderResponse;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.service.OrderQueryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderQueryController {

    private final OrderQueryService orders;

    public OrderQueryController(OrderQueryService orders) {
        this.orders = orders;
    }

    @GetMapping
    public List<OrderResponse> findAll(@RequestParam(name = "status", required = false) OrderStatus status) {
        return orders.findAll(status);
    }

    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable long id) {
        return orders.findById(id);
    }
}
