package com.ghanshyam.receptionist.agent;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import com.ghanshyam.receptionist.catalog.ServiceItemResponse;
import com.ghanshyam.receptionist.schedule.WorkingHoursSlot;

public record AgentContextResponse(
        UUID businessId,
        String businessName,
        String address,
        String phone,
        String timezone,
        LocalDate today,          // e.g. 2026-12-19
        String todayWeekday,      // e.g. "SATURDAY"
        String todayWeekdayHi,    // e.g. "शनिवार"
        LocalTime nowTime,        // current time at the shop
        List<ServiceItemResponse> services,
        List<WorkingHoursSlot> workingHours
) {
}