package com.trivium.tallerbrisa.mail;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.trivium.tallerbrisa.order.OrderLine;
import com.trivium.tallerbrisa.order.OrderSummary;

class BrevoOrderConfirmationSenderTest {
    private static final String API_URL = "https://api.brevo.test";

    private MockRestServiceServer server;
    private BrevoOrderConfirmationSender sender;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(API_URL).defaultHeader("api-key", "test-key");
        server = MockRestServiceServer.bindTo(builder).build();
        MailProperties properties = new MailProperties("test-key", API_URL, "hola@tresdevs.com", "Taller Brisa");
        sender = new BrevoOrderConfirmationSender(builder.build(), properties, new OrderEmailTemplate());
    }

    @Test
    void sendsEmailToCustomerThroughBrevo() {
        server.expect(requestTo(API_URL + "/v3/smtp/email"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("api-key", "test-key"))
                .andExpect(jsonPath("$.sender.email").value("hola@tresdevs.com"))
                .andExpect(jsonPath("$.to[0].email").value("marta@example.com"))
                .andExpect(jsonPath("$.subject").value("Taller Brisa · Pedido TB-1234ABCD confirmado"))
                .andRespond(withStatus(HttpStatus.CREATED));

        sender.send(summary());

        server.verify();
    }

    @Test
    void wrapsBrevoErrors() {
        server.expect(requestTo(API_URL + "/v3/smtp/email")).andRespond(withBadRequest());

        assertThatThrownBy(() -> sender.send(summary())).isInstanceOf(OrderConfirmationException.class);
    }

    private OrderSummary summary() {
        return new OrderSummary(
                "TB-1234ABCD",
                "Marta",
                "marta@example.com",
                List.of(new OrderLine("Taza Duna", 1, 1800)),
                1800,
                490);
    }
}
