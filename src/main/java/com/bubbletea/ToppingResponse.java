package com.bubbletea;

import com.bubbletea.model.Topping;

public record ToppingResponse(String code, int priceFen) {

    public static ToppingResponse from(Topping topping) {
        return new ToppingResponse(topping.getCode(), topping.getPriceFen());
    }
}
