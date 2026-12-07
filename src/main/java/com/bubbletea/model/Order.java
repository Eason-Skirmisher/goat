package com.bubbletea.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "customer_order")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
    @OrderBy("id ASC")
    private List<Cup> cups = new ArrayList<>();

    @Column(name = "subtotal_fen", nullable = false)
    private int subtotalFen;

    @Column(name = "discount_fen", nullable = false)
    private int discountFen;

    @Column(name = "total_fen", nullable = false)
    private int totalFen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Promotion promotion;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected Order() {
    }

    public Order(Customer customer) {
        this.customer = Objects.requireNonNull(customer);
        this.status = OrderStatus.NEW;
        this.promotion = Promotion.NONE;
        this.createdAt = LocalDateTime.now();
    }

    public Cup addCup(Drink drink, Size size, Ice ice, List<String> toppings, int priceFen) {
        requireNew();
        Cup cup = new Cup(this, drink, size, ice, toppings, priceFen);
        cups.add(cup);
        return cup;
    }

    public void pay() {
        requireNew();
        if (cups.isEmpty()) {
            throw new IllegalStateException("Cannot pay an order with no cups");
        }

        subtotalFen = cups.stream().mapToInt(Cup::getPriceFen).sum();
        totalFen = subtotalFen - discountFen;
        status = OrderStatus.PAID;
    }

    public void cancel() {
        requireNew();
        status = OrderStatus.CANCELLED;
    }

    private void requireNew() {
        if (status != OrderStatus.NEW) {
            throw new IllegalStateException("Order " + id + " is " + status + ": it cannot change");
        }
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<Cup> getCups() {
        return List.copyOf(cups);
    }

    public int getSubtotalFen() {
        return subtotalFen;
    }

    public int getDiscountFen() {
        return discountFen;
    }

    public int getTotalFen() {
        return totalFen;
    }

    public Promotion getPromotion() {
        return promotion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
