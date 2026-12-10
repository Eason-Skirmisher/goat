package com.bubbletea.model;

import com.bubbletea.BadRequestException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderStateTest {
    @Test
    void paysWithCalculatedDiscount() {
        Order order = newOrderWithCup();

        order.pay(Promotion.STUDENT, 220);

        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(2200, order.getSubtotalFen());
        assertEquals(220, order.getDiscountFen());
        assertEquals(1980, order.getTotalFen());
        assertEquals(Promotion.STUDENT, order.getPromotion());
    }

    @Test
    void rejectsDiscountAboveSubtotalWithoutMarkingOrderPaid() {
        Order order = newOrderWithCup();

        assertThrows(IllegalArgumentException.class, () -> order.pay(Promotion.STUDENT, 2201));

        assertEquals(OrderStatus.NEW, order.getStatus());
        assertEquals(Promotion.NONE, order.getPromotion());
        assertEquals(0, order.getDiscountFen());
    }

    @Test
    void rejectsPaymentForAnEmptyOrderWithInvalidState() {
        Order order = new Order(new Customer("Student", CustomerType.STUDENT));

        BadRequestException error = assertThrows(BadRequestException.class, order::pay);

        assertEquals("INVALID_STATE", error.getError());
        assertEquals(OrderStatus.NEW, order.getStatus());
    }

    @Test
    void rejectsChangesToAPaidOrderWithInvalidState() {
        Order order = newOrderWithCup();
        order.pay();
        Drink drink = order.getCups().get(0).getDrink();

        BadRequestException payError = assertThrows(BadRequestException.class, order::pay);
        BadRequestException cancelError = assertThrows(BadRequestException.class, order::cancel);
        BadRequestException addCupError = assertThrows(BadRequestException.class,
                () -> order.addCup(drink, Size.M, Ice.NORMAL, List.of(), 1400));
        BadRequestException removeCupError = assertThrows(BadRequestException.class,
                () -> order.removeCup(1L));

        assertEquals("INVALID_STATE", payError.getError());
        assertEquals("INVALID_STATE", cancelError.getError());
        assertEquals("INVALID_STATE", addCupError.getError());
        assertEquals("INVALID_STATE", removeCupError.getError());
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(1, order.getCups().size());
        assertEquals(0, order.getDiscountFen());
        assertEquals(2200, order.getTotalFen());
        assertEquals(Promotion.NONE, order.getPromotion());
    }

    @Test
    void cancelsANewOrder() {
        Order order = new Order(new Customer("Student", CustomerType.STUDENT));

        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    private Order newOrderWithCup() {
        Customer customer = new Customer("Student", CustomerType.STUDENT);
        Drink drink = new Drink("D01", "Classic Milk Tea", DrinkKind.DRINK, 1400);
        Order order = new Order(customer);
        order.addCup(drink, Size.L, Ice.NORMAL, List.of("PEARL", "PUDDING"), 2200);
        return order;
    }
}
