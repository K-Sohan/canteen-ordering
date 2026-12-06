package com.canteen;

import jakarta.persistence.*;
import java.security.SecureRandom;

@Entity
public class FoodOrder {
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String customerName;
    private String items;
    private double total;
    private String status = "PLACED";
    @Column(unique = true)
    private String trackingCode;   // private code so customers can only open their own order

    public FoodOrder() {}
    public FoodOrder(String customerName, String items, double total) {
        this.customerName = customerName;
        this.items = items;
        this.total = total;
        this.trackingCode = newCode();
    }

    private static String newCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        return sb.toString();
    }

    public Long getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getItems() { return items; }
    public double getTotal() { return total; }
    public String getStatus() { return status; }
    public String getTrackingCode() { return trackingCode; }

    /** PLACED -> PREPARING -> READY */
    public void advanceStatus() {
        if ("PLACED".equals(status)) status = "PREPARING";
        else if ("PREPARING".equals(status)) status = "READY";
    }
}
