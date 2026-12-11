package com.bubbletea.controller;

import com.bubbletea.dto.CustomerRequest;
import com.bubbletea.dto.CustomerResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.service.CustomerService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customers;

    public CustomerController(CustomerService customers) {
        this.customers = customers;
    }

    @GetMapping
    public List<CustomerResponse> findAll() {
        return customers.findAll();
    }

    @GetMapping("/{id}")
    public CustomerResponse findById(@PathVariable long id) {
        return customers.findById(id);
    }

    @GetMapping("/{id}/orders")
    public List<OrderResponse> orders(@PathVariable long id) {
        return customers.ordersOf(id);
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customers.create(request));
    }

    @PutMapping("/{id}")
    public CustomerResponse replace(@PathVariable long id, @Valid @RequestBody CustomerRequest request) {
        return customers.replace(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        customers.delete(id);
        return ResponseEntity.noContent().build();
    }
}
