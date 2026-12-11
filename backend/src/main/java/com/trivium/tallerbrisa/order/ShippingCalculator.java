package com.trivium.tallerbrisa.order;

import org.springframework.stereotype.Component;

@Component
public class ShippingCalculator {
    private static final long FREE_SHIPPING_THRESHOLD_CENTS = 6000;
    private static final long STANDARD_SHIPPING_CENTS = 490;

    public long calculate(long subtotalCents) {
        return subtotalCents >= FREE_SHIPPING_THRESHOLD_CENTS ? 0 : STANDARD_SHIPPING_CENTS;
    }
}
