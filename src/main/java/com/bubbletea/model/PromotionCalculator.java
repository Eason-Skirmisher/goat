package com.bubbletea.model;

import java.util.List;

public final class PromotionCalculator {

    public record Result(Promotion promotion, int discountFen) {
    }

    private PromotionCalculator() {
    }

    public static Result best(int subtotalFen, List<Integer> cupPricesFen, boolean student) {
        int studentDiscount = student ? subtotalFen * 10 / 100 : 0;
        int duoDiscount = cupPricesFen.size() >= 2 ? cheapestCup(cupPricesFen) / 2 : 0;
        int bigOrderDiscount = subtotalFen >= 10000 ? 1500 : 0;

        int best = 0;
        Promotion promotion = Promotion.NONE;
        if (studentDiscount > best) {
            best = studentDiscount;
            promotion = Promotion.STUDENT;
        }
        if (duoDiscount > best) {
            best = duoDiscount;
            promotion = Promotion.DUO;
        }
        if (bigOrderDiscount > best) {
            best = bigOrderDiscount;
            promotion = Promotion.BIG_ORDER;
        }
        return new Result(promotion, best);
    }

    private static int cheapestCup(List<Integer> cupPricesFen) {
        int cheapest = Integer.MAX_VALUE;
        for (int priceFen : cupPricesFen) {
            cheapest = Math.min(cheapest, priceFen);
        }
        return cheapest;
    }
}
