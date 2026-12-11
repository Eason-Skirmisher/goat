package com.bubbletea.service;

import com.bubbletea.dto.ReportResponse;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.repository.OrderRepository;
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
        return new ReportResponse(
                orders.sumTotalFenByStatus(OrderStatus.PAID),
                orders.countByStatus(OrderStatus.PAID));
    }
}
