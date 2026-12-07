package com.bubbletea.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "topping")
public class Topping {

    @Id
    private String code;

    @Column(name = "price_fen")
    private int priceFen;

    protected Topping() {
    }

    public Topping(String code, int priceFen) {
        this.code = code;
        this.priceFen = priceFen;
    }

    public String getCode() {
        return code;
    }

    public int getPriceFen() {
        return priceFen;
    }
}
