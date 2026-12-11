package com.trivium.tallerbrisa.order;

public record OrderResponse(String reference, long totalCents, boolean confirmationSent) {
}
