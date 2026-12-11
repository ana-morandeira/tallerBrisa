package com.trivium.tallerbrisa.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.trivium.tallerbrisa.order.OrderSummary;

public class LoggingOrderConfirmationSender implements OrderConfirmationSender {
    private static final Logger log = LoggerFactory.getLogger(LoggingOrderConfirmationSender.class);

    private final OrderEmailTemplate template;

    public LoggingOrderConfirmationSender(OrderEmailTemplate template) {
        this.template = template;
    }

    @Override
    public void send(OrderSummary summary) {
        OrderEmail email = template.render(summary);
        log.info("Email de confirmación (sin BREVO_API_KEY, no se envía) para {}:\n{}\n{}",
                summary.customerEmail(), email.subject(), email.textContent());
    }
}
