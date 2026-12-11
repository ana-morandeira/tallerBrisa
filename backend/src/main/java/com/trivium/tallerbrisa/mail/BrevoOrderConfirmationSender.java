package com.trivium.tallerbrisa.mail;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.trivium.tallerbrisa.order.OrderSummary;

public class BrevoOrderConfirmationSender implements OrderConfirmationSender {
    private static final String SEND_EMAIL_PATH = "/v3/smtp/email";

    private final RestClient restClient;
    private final MailProperties properties;
    private final OrderEmailTemplate template;

    public BrevoOrderConfirmationSender(RestClient restClient, MailProperties properties, OrderEmailTemplate template) {
        this.restClient = restClient;
        this.properties = properties;
        this.template = template;
    }

    @Override
    public void send(OrderSummary summary) {
        OrderEmail email = template.render(summary);
        BrevoEmailRequest request = new BrevoEmailRequest(
                new BrevoContact(properties.senderEmail(), properties.senderName()),
                List.of(new BrevoContact(summary.customerEmail(), summary.customerName())),
                email.subject(),
                email.htmlContent(),
                email.textContent());
        try {
            restClient.post()
                    .uri(SEND_EMAIL_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw new OrderConfirmationException("Brevo rechazó el envío del email", exception);
        }
    }

    public record BrevoContact(String email, String name) {
    }

    public record BrevoEmailRequest(
            BrevoContact sender,
            List<BrevoContact> to,
            String subject,
            String htmlContent,
            String textContent) {
    }
}
