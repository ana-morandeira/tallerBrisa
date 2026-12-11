package com.trivium.tallerbrisa.mail;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mail")
public record MailProperties(String apiKey, String apiUrl, String senderEmail, String senderName) {
    public boolean hasApiKey() {
        return apiKey != null && !apiKey.isBlank();
    }
}
