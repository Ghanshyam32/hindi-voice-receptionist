package com.ghanshyam.receptionist.booking;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        String serviceName,
        String customerName,
        String customerPhone,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        AppointmentStatus status
) {
    static AppointmentResponse from(Appointment a) {
        return new AppointmentResponse(
                a.getId(),
                a.getService().getName(),
                a.getCustomer().getName(),
                a.getCustomer().getPhone(),
                a.getStartsAt(),
                a.getEndsAt(),
                a.getStatus());
    }
}