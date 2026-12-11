package com.trivium.tallerbrisa.mail;

import com.trivium.tallerbrisa.order.OrderSummary;

public interface OrderConfirmationSender {
    void send(OrderSummary summary);
}
