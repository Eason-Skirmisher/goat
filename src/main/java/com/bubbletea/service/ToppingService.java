package com.bubbletea.service;

import com.bubbletea.dto.ToppingResponse;
import com.bubbletea.repository.ToppingRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ToppingService {

    private final ToppingRepository toppings;

    public ToppingService(ToppingRepository toppings) {
        this.toppings = toppings;
    }

    public List<ToppingResponse> findAll() {
        return toppings.findAll().stream()
                .map(ToppingResponse::from)
                .toList();
    }
}