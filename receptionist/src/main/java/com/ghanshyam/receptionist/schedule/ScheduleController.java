package com.ghanshyam.receptionist.schedule;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/businesses/{businessId}/working-hours")
public class ScheduleController {

    private final ScheduleService schedule;

    public ScheduleController(ScheduleService schedule) {
        this.schedule = schedule;
    }

    @PutMapping   // PUT = "replace the whole thing"
    public List<WorkingHoursSlot> replaceWeek(@PathVariable UUID businessId,
                                              @Valid @RequestBody SetWorkingHoursRequest request) {
        return schedule.replaceWeek(businessId, request);
    }

    @GetMapping
    public List<WorkingHoursSlot> list(@PathVariable UUID businessId) {
        return schedule.list(businessId);
    }
}