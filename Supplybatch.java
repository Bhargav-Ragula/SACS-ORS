package com.example.demo;

import java.io.Serializable;
import java.time.LocalDate;

public class supplybatch implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;         // unique supply batch ID
    private String farmId;     // which farm supplied the milk
    private LocalDate date;
    private double quantity;   // in liters

    public supplybatch(String id, String farmId, LocalDate date, double quantity) {
        this.id = id;
        this.farmId = farmId;
        this.date = date;
        this.quantity = quantity;
    }

    public String getId() { return id; }
    public String getFarmId() { return farmId; }
    public LocalDate getDate() { return date; }
    public double getQuantity() { return quantity; }

    @Override
    public String toString() {
        return id + " | Farm: " + farmId + " | " + date + " | " + quantity + "L";
    }
}
