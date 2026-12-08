package com.bubbletea.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CupPriceTest {
    private final Drink classicMilkTea = new Drink("D01", "Classic Milk Tea", DrinkKind.DRINK, 1400);

    @Test
    void largeMilkTeaWithPearlAndPuddingCosts2200Fen() {
        List<Topping> toppings = List.of(new Topping("PEARL", 200), new Topping("PUDDING", 300));

        assertEquals(2200, PriceRules.cupPrice(classicMilkTea, Size.L, toppings));
    }

    @Test
    void largeMilkTeaWithoutToppingsCosts1700Fen() {
        assertEquals(1700, PriceRules.cupPrice(classicMilkTea, Size.L, List.of()));
    }
}
