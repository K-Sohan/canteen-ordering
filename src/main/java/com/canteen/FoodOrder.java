package com.canteen;

import jakarta.persistence.*;

@Entity
public class FoodOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String customerName;
    private String items;
    private double total;
    private String status = "PLACED";

    public FoodOrder() {}
    public FoodOrder(String customerName, String items, double total) {
        this.customerName = customerName;
        this.items = items;
        this.total = total;
    }

    public Long getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getItems() { return items; }
    public double getTotal() { return total; }
    public String getStatus() { return status; }

    /** PLACED -> PREPARING -> READY */
    public void advanceStatus() {
        if ("PLACED".equals(status)) status = "PREPARING";
        else if ("PREPARING".equals(status)) status = "READY";
    }
}
