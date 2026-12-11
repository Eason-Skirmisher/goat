package com.bubbletea.service;

import com.bubbletea.BadRequestException;
import com.bubbletea.dto.CustomerRequest;
import com.bubbletea.dto.CustomerResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.model.Customer;
import com.bubbletea.NotFoundException;
import com.bubbletea.repository.CustomerRepository;
import com.bubbletea.repository.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customers;
    private final OrderRepository orders;
    private final OrderQueryService orderQueries;

    public CustomerService(CustomerRepository customers, OrderRepository orders,
                           OrderQueryService orderQueries) {
        this.customers = customers;
        this.orders = orders;
        this.orderQueries = orderQueries;
    }

    public List<OrderResponse> ordersOf(long customerId) {
        findCustomer(customerId);
        return orderQueries.findByCustomer(customerId);
    }

    public List<CustomerResponse> findAll() {
        return customers.findAll().stream()
                .map(CustomerResponse::from)
                .toList();
    }

    public CustomerResponse findById(long id) {
        return CustomerResponse.from(findCustomer(id));
    }

    public CustomerResponse create(CustomerRequest request) {
        Customer customer = new Customer(request.name(), request.type());
        return CustomerResponse.from(customers.save(customer));
    }

    public CustomerResponse replace(long id, CustomerRequest request) {
        Customer customer = findCustomer(id);
        customer.update(request.name(), request.type());
        return CustomerResponse.from(customers.save(customer));
    }

    public void delete(long id) {
        findCustomer(id);
        if (orders.existsByCustomerId(id)) {
            throw new BadRequestException("CUSTOMER_HAS_ORDERS", "Customer " + id + " has orders");
        }
        customers.deleteById(id);
    }

    private Customer findCustomer(long id) {
        return customers.findById(id)
                .orElseThrow(() -> new NotFoundException("UNKNOWN_CUSTOMER", "Customer " + id + " does not exist"));
    }
}
