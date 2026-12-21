package com.ghanshyam.receptionist.notify;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class WhatsAppClient {

    private final WhatsAppProperties props;
    private final RestClient restClient;

    public WhatsAppClient(WhatsAppProperties props) {
        this.props = props;
        this.restClient = RestClient.builder()
                .baseUrl("https://graph.facebook.com/" + props.apiVersion())
                .build();
    }

    /** Sends our approved template. 'values' fill {{1}}, {{2}}, ... in order. */
    public String sendTemplate(String toPhone, List<String> values) {
        // Build the "parameters" list: [{"type":"text","text":"..."}, ...]
        List<Map<String, String>> parameters = values.stream()
                .map(v -> Map.of("type", "text", "text", v))
                .toList();

        // The same JSON body you used in Postman
        Map<String, Object> body = Map.of(
                "messaging_product", "whatsapp",
                "to", toPhone,
                "type", "template",
                "template", Map.of(
                        "name", props.templateName(),
                        "language", Map.of("code", props.templateLanguage()),
                        "components", List.of(Map.of(
                                "type", "body",
                                "parameters", parameters))));

        return restClient.post()
                .uri("/{phoneNumberId}/messages", props.phoneNumberId())
                .header("Authorization", "Bearer " + props.accessToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()          // throws an exception on 4xx/5xx
                .body(String.class); // Meta's response, for logging
    }
}