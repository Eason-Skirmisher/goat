package com.bubbletea.controller;

import com.bubbletea.dto.CupRequest;
import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.OrderRequest;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orders.create(request.customerId()));
    }

    @PostMapping("/{id}/cups")
    public ResponseEntity<CupResponse> addCup(@PathVariable long id, @Valid @RequestBody CupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orders.addCup(id, request));
    }

    @DeleteMapping("/{id}/cups/{cupId}")
    public ResponseEntity<Void> removeCup(@PathVariable long id, @PathVariable long cupId) {
        orders.removeCup(id, cupId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/pay")
    public OrderResponse pay(@PathVariable long id) {
        return orders.pay(id);
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable long id) {
        return orders.cancel(id);
    }
}
