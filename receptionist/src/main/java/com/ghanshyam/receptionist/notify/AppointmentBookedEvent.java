package com.ghanshyam.receptionist.notify;

import java.time.OffsetDateTime;

/** Everything needed for the message, copied at booking time. */
public record AppointmentBookedEvent(
        String customerName,
        String customerPhone,
        String businessName,
        String serviceName,
        OffsetDateTime startsAt,
        String timezone
) {
}