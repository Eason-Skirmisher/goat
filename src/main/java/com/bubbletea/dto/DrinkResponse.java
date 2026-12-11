package com.bubbletea.dto;

import com.bubbletea.model.Drink;
import com.bubbletea.model.DrinkKind;
import com.bubbletea.model.PriceRules;
import com.bubbletea.model.Size;

public record DrinkResponse(String id, String name, DrinkKind kind, int priceMFen, int priceLFen) {

    public static DrinkResponse from(Drink drink) {
        int priceLFen = PriceRules.drinkPrice(drink.getKind(), drink.getPriceMFen(), Size.L);
        return new DrinkResponse(drink.getId(), drink.getName(), drink.getKind(), drink.getPriceMFen(), priceLFen);
    }
}
