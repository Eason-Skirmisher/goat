package com.bubbletea.model;

import java.util.List;

public final class PriceRules {

    private PriceRules() {
    }

    public static int drinkPrice(DrinkKind kind, int priceMFen, Size size) {
        if (size == Size.M) {
            return priceMFen;
        }
        return priceMFen + sizeExtraFen(kind);
    }

    public static int toppingsPrice(List<Topping> toppings) {
        int totalFen = 0;
        for (Topping topping : toppings) {
            totalFen += topping.getPriceFen();
        }
        return totalFen;
    }

    public static int cupPrice(Drink drink, Size size, List<Topping> toppings) {
        int drinkPriceFen = drinkPrice(drink.getKind(), drink.getPriceMFen(), size);
        return drinkPriceFen + toppingsPrice(toppings);
    }

    private static int sizeExtraFen(DrinkKind kind) {
        return switch (kind) {
            case DRINK -> 300;
            case FRUIT_TEA -> 400;
            case SMOOTHIE -> 500;
        };
    }
}
