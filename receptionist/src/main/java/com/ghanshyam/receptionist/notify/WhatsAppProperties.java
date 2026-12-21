package com.ghanshyam.receptionist.notify;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "whatsapp")
public record WhatsAppProperties(
        boolean enabled,
        String apiVersion,
        String phoneNumberId,
        String accessToken,
        String templateName,
        String templateLanguage
) {
}