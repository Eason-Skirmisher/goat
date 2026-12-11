package com.bubbletea.model;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;



class PromotionCalculatorTest {

    @Test
    void aStudentGetsTenPercentOfTheSubtotal() {
        PromotionCalculator.Result result = PromotionCalculator.best(2200, List.of(2200), true);
        assertEquals(Promotion.STUDENT, result.promotion());
        assertEquals(220, result.discountFen());
    }

    @Test
    void twoCupsHalveTheCheapestOne() {
        PromotionCalculator.Result result = PromotionCalculator.best(3900, List.of(2200, 1700), false);
        assertEquals(Promotion.DUO, result.promotion());
        assertEquals(850, result.discountFen());
    }

    @Test
    void aSubtotalOfOneHundredYuanTakesFifteenHundred() {
        PromotionCalculator.Result result = PromotionCalculator.best(11000, List.of(11000), false);
        assertEquals(Promotion.BIG_ORDER, result.promotion());
        assertEquals(1500, result.discountFen());
    }

    @Test
    void onlyTheBiggestDiscountIsKept() {
        PromotionCalculator.Result result =
                PromotionCalculator.best(12000, List.of(2500, 2500, 7000), true);
        assertEquals(Promotion.BIG_ORDER, result.promotion());
        assertEquals(1500, result.discountFen());
    }

    @Test
    void theFirstPromotionWinsWhenTwoDiscountsAreEqual() {
        PromotionCalculator.Result result = PromotionCalculator.best(3000, List.of(600, 2400), true);
        assertEquals(Promotion.STUDENT, result.promotion());
        assertEquals(300, result.discountFen());
    }

    @Test
    void aSingleRegularCupHasNoDiscount() {
        PromotionCalculator.Result result = PromotionCalculator.best(2200, List.of(2200), false);
        assertEquals(Promotion.NONE, result.promotion());
        assertEquals(0, result.discountFen());
    }
}
