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
    void rejectsCancellingAPaidOrderWithInvalidState() {
        Order order = newOrderWithCup();
        order.pay();

        BadRequestException error = assertThrows(BadRequestException.class, order::cancel);

        assertEquals("INVALID_STATE", error.getError());
        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    private Order newOrderWithCup() {
        Customer customer = new Customer("Student", CustomerType.STUDENT);
        Drink drink = new Drink("D01", "Classic Milk Tea", DrinkKind.DRINK, 1400);
        Order order = new Order(customer);
        order.addCup(drink, Size.L, Ice.NORMAL, List.of("PEARL", "PUDDING"), 2200);
        return order;
    }
}
