package com.bubbletea.model;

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
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "cup")
public class Cup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "drink_id", nullable = false)
    private Drink drink;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 1)
    private Size size;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Ice ice;

    @Column(nullable = false, length = 60)
    private String toppings;

    @Column(name = "price_fen", nullable = false)
    private int priceFen;

    protected Cup() {
    }

    Cup(Order order, Drink drink, Size size, Ice ice, List<String> toppings, int priceFen) {
        this.order = order;
        this.drink = Objects.requireNonNull(drink);
        this.size = Objects.requireNonNull(size);
        this.ice = Objects.requireNonNull(ice);
        this.toppings = String.join(",", List.copyOf(toppings));
        this.priceFen = priceFen;
    }

    public Long getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public Drink getDrink() {
        return drink;
    }

    public Size getSize() {
        return size;
    }

    public Ice getIce() {
        return ice;
    }

    public List<String> getToppings() {
        return toppings.isEmpty() ? List.of() : List.of(toppings.split(","));
    }

    public int getPriceFen() {
        return priceFen;
    }
}
