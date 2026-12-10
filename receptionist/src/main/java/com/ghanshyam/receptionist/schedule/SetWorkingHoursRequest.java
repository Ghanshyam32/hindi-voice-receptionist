package com.ghanshyam.receptionist.schedule;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record SetWorkingHoursRequest(
        @NotNull List<@Valid WorkingHoursSlot> hours
) {
}