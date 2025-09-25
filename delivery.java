package com.example.demo;

import java.io.Serializable;
import java.time.LocalDate;

public class delivery implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id, dairyId, tankerRegNumber;
    private LocalDate date;
    private double quantity;

    public delivery(String id, String dairyId, LocalDate date, double quantity, String tankerRegNumber) {
        this.id = id;
        this.dairyId = dairyId;
        this.date = date;
        this.quantity = quantity;
        this.tankerRegNumber = tankerRegNumber;
    }

    public String getId() { return id; }
    public String getDairyId() { return dairyId; }
    public LocalDate getDate() { return date; }
    public double getQuantity() { return quantity; }
    public String getTankerRegNumber() { return tankerRegNumber; }

    @Override
    public String toString() {
        return id + " | Dairy: " + dairyId + " | " + date + " | " + quantity + "L | Tanker: " + tankerRegNumber;
    }
}
