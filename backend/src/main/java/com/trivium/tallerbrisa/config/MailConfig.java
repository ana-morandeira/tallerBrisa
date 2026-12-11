package com.trivium.tallerbrisa.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import com.trivium.tallerbrisa.mail.BrevoOrderConfirmationSender;
import com.trivium.tallerbrisa.mail.LoggingOrderConfirmationSender;
import com.trivium.tallerbrisa.mail.MailProperties;
import com.trivium.tallerbrisa.mail.OrderConfirmationSender;
import com.trivium.tallerbrisa.mail.OrderEmailTemplate;

@Configuration
@EnableConfigurationProperties(MailProperties.class)
public class MailConfig {
    private static final String API_KEY_HEADER = "api-key";

    @Bean
    public OrderConfirmationSender orderConfirmationSender(MailProperties properties, OrderEmailTemplate template) {
        if (!properties.hasApiKey()) {
            return new LoggingOrderConfirmationSender(template);
        }
        RestClient restClient = RestClient.builder()
                .baseUrl(properties.apiUrl())
                .defaultHeader(API_KEY_HEADER, properties.apiKey())
                .build();
        return new BrevoOrderConfirmationSender(restClient, properties, template);
    }
}
