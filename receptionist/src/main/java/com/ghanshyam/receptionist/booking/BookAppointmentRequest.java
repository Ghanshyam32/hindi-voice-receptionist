package com.ghanshyam.receptionist.booking;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.validation.constraints.*;

public record BookAppointmentRequest(
        @NotNull UUID serviceId,
        @NotNull @Future OffsetDateTime startsAt,   // @Future = must be in the future
        @NotBlank @Size(max = 100) String customerName,
        @NotBlank @Size(max = 20) String customerPhone
) {
}