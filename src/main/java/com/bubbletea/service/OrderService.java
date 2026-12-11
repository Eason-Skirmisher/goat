package com.bubbletea.service;

import com.bubbletea.BadRequestException;
import com.bubbletea.dto.CupRequest;
import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Customer;
import com.bubbletea.model.CustomerType;
import com.bubbletea.model.Drink;
import com.bubbletea.model.DrinkKind;
import com.bubbletea.model.Ice;
import com.bubbletea.model.Order;
import com.bubbletea.model.PriceRules;
import com.bubbletea.model.Promotion;
import com.bubbletea.model.PromotionCalculator;
import com.bubbletea.model.Size;
import com.bubbletea.model.Topping;
import com.bubbletea.NotFoundException;
import com.bubbletea.repository.CupRepository;
import com.bubbletea.repository.CustomerRepository;
import com.bubbletea.repository.DrinkRepository;
import com.bubbletea.repository.OrderRepository;
import com.bubbletea.repository.ToppingRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final CustomerRepository customers;
    private final OrderRepository orders;
    private final DrinkRepository drinks;
    private final ToppingRepository toppings;
    private final CupRepository cups;

    public OrderService(CustomerRepository customers, OrderRepository orders,
                        DrinkRepository drinks, ToppingRepository toppings, CupRepository cups) {
        this.customers = customers;
        this.orders = orders;
        this.drinks = drinks;
        this.toppings = toppings;
        this.cups = cups;
    }

    @Transactional
    public OrderResponse create(long customerId) {
        Customer customer = customers.findById(customerId)
                .orElseThrow(() -> new BadRequestException(
                        "UNKNOWN_CUSTOMER", "Customer " + customerId + " does not exist"));

        Order order = orders.save(new Order(customer));
        return toOrderResponse(order);
    }

    @Transactional
    public CupResponse addCup(long orderId, CupRequest request) {
        Order order = findOrder(orderId);
        order.requireNew();

        Drink drink = drinks.findById(request.drinkId())
                .orElseThrow(() -> new BadRequestException(
                        "UNKNOWN_DRINK", "Drink " + request.drinkId() + " does not exist"));
        validateIce(drink.getKind(), request.ice());
        List<Topping> selectedToppings = findToppings(drink.getKind(), request.toppings());
        int priceFen = PriceRules.cupPrice(drink, request.size(), selectedToppings);

        Cup cup = order.addCup(drink, request.size(), request.ice(), request.toppings(), priceFen);
        Cup savedCup = cups.save(cup);
        return toCupResponse(savedCup);
    }

    @Transactional
    public void removeCup(long orderId, long cupId) {
        Order order = findOrder(orderId);
        Cup cup = order.removeCup(cupId)
                .orElseThrow(() -> new NotFoundException(
                        "UNKNOWN_CUP", "No cup with id " + cupId + " in order " + orderId));
        cups.delete(cup);
    }

    @Transactional
    public OrderResponse pay(long orderId) {
        Order order = findOrder(orderId);
        List<Integer> cupPricesFen = new ArrayList<>();
        for (Cup cup : order.getCups()) {
            cupPricesFen.add(cup.getPriceFen());
        }
        int subtotalFen = 0;
        for (int priceFen : cupPricesFen) {
            subtotalFen += priceFen;
        }
        boolean student = order.getCustomer().getType() == CustomerType.STUDENT;
        PromotionCalculator.Result promotion = PromotionCalculator.best(subtotalFen, cupPricesFen, student);
        order.pay(promotion.promotion(), promotion.discountFen());
        Order savedOrder = orders.save(order);
        return toOrderResponse(savedOrder);
    }

    @Transactional
    public OrderResponse cancel(long orderId) {
        Order order = findOrder(orderId);
        order.cancel();
        Order savedOrder = orders.save(order);
        return toOrderResponse(savedOrder);
    }

    private Order findOrder(long orderId) {
        return orders.findById(orderId)
                .orElseThrow(() -> new NotFoundException("UNKNOWN_ORDER", "No order with id " + orderId));
    }

    private OrderResponse toOrderResponse(Order order) {
        List<CupResponse> cupResponses = new ArrayList<>();
        for (Cup cup : order.getCups()) {
            cupResponses.add(toCupResponse(cup));
        }
        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getStatus(),
                cupResponses,
                order.getSubtotalFen(),
                order.getDiscountFen(),
                order.getTotalFen(),
                order.getPromotion(),
                order.getCreatedAt().withNano(0));
    }

    private CupResponse toCupResponse(Cup cup) {
        return new CupResponse(
                cup.getId(),
                cup.getDrink().getId(),
                cup.getDrink().getName(),
                cup.getSize(),
                cup.getIce(),
                cup.getToppings(),
                cup.getPriceFen());
    }

    private void validateIce(DrinkKind kind, Ice ice) {
        boolean allowed = switch (kind) {
            case DRINK -> true;
            case FRUIT_TEA -> ice != Ice.HOT;
            case SMOOTHIE -> ice == Ice.NORMAL;
        };
        if (!allowed) {
            throw new BadRequestException("ICE_NOT_ALLOWED", "Ice " + ice + " is not allowed for " + kind);
        }
    }

    private List<Topping> findToppings(DrinkKind kind, List<String> codes) {
        int maxToppings = kind == DrinkKind.SMOOTHIE ? 1 : 3;
        if (codes.size() > maxToppings) {
            String limit = maxToppings == 1 ? "1 topping is allowed" : maxToppings + " toppings are allowed";
            throw new BadRequestException("TOO_MANY_TOPPINGS", "At most " + limit);
        }
        Set<String> seen = new HashSet<>();
        List<Topping> selected = new ArrayList<>();
        for (String code : codes) {
            if (code == null || code.isBlank()) {
                throw new BadRequestException("INVALID_DATA", "A topping code must not be blank");
            }
            if (!seen.add(code)) {
                throw new BadRequestException("DUPLICATE_TOPPING", "The same topping cannot be added twice");
            }
            Topping topping = toppings.findById(code)
                    .orElseThrow(() -> new BadRequestException(
                            "INVALID_DATA", "Topping " + code + " does not exist"));
            selected.add(topping);
        }
        return selected;
    }
}
