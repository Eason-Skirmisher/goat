package com.bubbletea;

import com.bubbletea.model.Drink;
import com.bubbletea.model.DrinkKind;
import com.bubbletea.model.PriceRules;
import com.bubbletea.model.Size;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;





class DrinkPriceTest {

    @Test
    void aLargeMilkTeaCostsThreeHundredMore() {
        assertEquals(1300, PriceRules.drinkPrice(DrinkKind.DRINK, 1000, Size.L));
    }

    @Test
    void aLargeFruitTeaCostsFourHundredMore() {
        assertEquals(1400, PriceRules.drinkPrice(DrinkKind.FRUIT_TEA, 1000, Size.L));
    }

    @Test
    void aLargeSmoothieCostsFiveHundredMore() {
        assertEquals(1500, PriceRules.drinkPrice(DrinkKind.SMOOTHIE, 1000, Size.L));
    }
}
