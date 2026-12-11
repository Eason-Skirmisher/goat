package com.bubbletea.controller;

import com.bubbletea.dto.DrinkResponse;
import com.bubbletea.service.DrinkService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/drinks")
public class DrinkController {

    private final DrinkService drinks;

    public DrinkController(DrinkService drinks) {
        this.drinks = drinks;
    }

    @GetMapping
    public List<DrinkResponse> findAll() {
        return drinks.findAll();
    }

    @GetMapping("/{id}")
    public DrinkResponse findById(@PathVariable String id) {
        return drinks.findById(id);
    }
}
