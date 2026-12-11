package com.trivium.tallerbrisa.order;

public record OrderLine(String productName, int quantity, long unitPriceCents) {
    public long totalCents() {
        return unitPriceCents * quantity;
    }
}
