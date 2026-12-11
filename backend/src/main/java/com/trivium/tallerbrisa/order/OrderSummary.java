package com.trivium.tallerbrisa.order;

import java.util.List;

public record OrderSummary(
        String reference,
        String customerName,
        String customerEmail,
        List<OrderLine> lines,
        long subtotalCents,
        long shippingCents
) {
    public long totalCents() {
        return subtotalCents + shippingCents;
    }
}
