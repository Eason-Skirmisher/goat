package com.bubbletea.service;

import com.bubbletea.dto.ReportResponse;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.repository.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private final OrderRepository orders;

    public ReportService(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public ReportResponse report() {
        List<Order> paidOrders = orders.findByStatus(OrderStatus.PAID);
        long revenueFen = paidOrders.stream().mapToLong(Order::getTotalFen).sum();
        return new ReportResponse(revenueFen, paidOrders.size());
    }
}
