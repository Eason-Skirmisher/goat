package com.bubbletea.controller;

import com.bubbletea.dto.ToppingResponse;
import com.bubbletea.service.ToppingService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/toppings")
public class ToppingController {

    private final ToppingService toppings;

    public ToppingController(ToppingService toppings) {
        this.toppings = toppings;
    }

    @GetMapping
    public List<ToppingResponse> findAll() {
        return toppings.findAll();
    }
}
