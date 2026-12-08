package com.bubbletea.dto;

import com.bubbletea.model.Ice;
import com.bubbletea.model.Size;

import java.util.List;

public record CupResponse(
        Long id,
        String drinkId,
        String drinkName,
        Size size,
        Ice ice,
        List<String> toppings,
        int priceFen) {
}
