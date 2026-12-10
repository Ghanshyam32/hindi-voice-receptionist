package com.ghanshyam.receptionist.schedule;

import java.time.DayOfWeek;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;

public record WorkingHoursSlot(
        @NotNull DayOfWeek dayOfWeek,   // JSON: "MONDAY"
        @NotNull LocalTime openTime,    // JSON: "10:00"
        @NotNull LocalTime closeTime    // JSON: "13:00"
) {
    static WorkingHoursSlot from(WorkingHours w) {
        return new WorkingHoursSlot(w.getDayOfWeek(), w.getOpenTime(), w.getCloseTime());
    }
}