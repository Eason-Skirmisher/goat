package com.bubbletea.service;

import com.bubbletea.dto.DrinkResponse;
import com.bubbletea.model.Drink;
import com.bubbletea.NotFoundException;
import com.bubbletea.repository.DrinkRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DrinkService {

    private final DrinkRepository drinks;

    public DrinkService(DrinkRepository drinks) {
        this.drinks = drinks;
    }

    public List<DrinkResponse> findAll() {
        return drinks.findAllByOrderByPriceMFenAsc().stream()
                .map(DrinkResponse::from)
                .toList();
    }

    public DrinkResponse findById(String id) {
        return DrinkResponse.from(findDrink(id));
    }

    private Drink findDrink(String id) {
        return drinks.findById(id)
                .orElseThrow(() -> new NotFoundException("UNKNOWN_DRINK", "Drink " + id + " does not exist"));
    }
}
