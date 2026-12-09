package com.ghanshyam.receptionist.catalog;

import java.util.UUID;

public record ServiceItemResponse(
        UUID id,
        String name,
        String nameHi,
        int durationMin,
        int priceInr
) {
    // Converts an entity into a response
    static ServiceItemResponse from(ServiceItem s) {
        return new ServiceItemResponse(s.getId(), s.getName(), s.getNameHi(), s.getDurationMin(), s.getPriceInr());
    }
}