package com.ghanshyam.receptionist.booking;

import java.time.OffsetDateTime;

public record SlotResponse(OffsetDateTime start, OffsetDateTime end) {
}