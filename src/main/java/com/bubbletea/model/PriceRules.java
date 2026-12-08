package com.bubbletea.model;

public final class PriceRules {

    private PriceRules() {
    }

    public static int drinkPrice(DrinkKind kind, int priceMFen, Size size) {
        if (size == Size.M) {
            return priceMFen;
        }
        return priceMFen + sizeExtraFen(kind);
    }

    private static int sizeExtraFen(DrinkKind kind) {
        return switch (kind) {
            case DRINK -> 300;
            case FRUIT_TEA -> 400;
            case SMOOTHIE -> 500;
        };
    }
}
