package com.pharmacy.app.model;

import java.time.LocalDateTime;

public class Purchase {
    private String medicineName;
    private int quantity;
    private double totalPrice;
    private LocalDateTime dateTime;

    public Purchase(String medicineName, int quantity, double totalPrice, LocalDateTime dateTime) {
        this.medicineName = medicineName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.dateTime = dateTime;
    }

    public String getMedicineName() { return medicineName; }
    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
    public LocalDateTime getDateTime() { return dateTime; }
}
