package com.ghanshyam.receptionist.agent;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.ghanshyam.receptionist.booking.*;

@RestController
@RequestMapping("/agent/businesses/{businessId}")
public class AgentController {

    private final AgentService agent;
    private final AvailabilityService availability;
    private final BookingService booking;

    public AgentController(AgentService agent, AvailabilityService availability, BookingService booking) {
        this.agent = agent;
        this.availability = availability;
        this.booking = booking;
    }

    @GetMapping("/context")
    public AgentContextResponse context(@PathVariable UUID businessId) {
        return agent.context(businessId);
    }

    @GetMapping("/availability")
    public List<SlotResponse> availability(@PathVariable UUID businessId,
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                           @RequestParam UUID serviceId) {
        return availability.freeSlots(businessId, date, serviceId);
    }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse book(@PathVariable UUID businessId,
                                    @Valid @RequestBody BookAppointmentRequest request) {
        return booking.book(businessId, request);
    }

    @GetMapping("/appointments")
    public List<AppointmentResponse> upcomingByPhone(@PathVariable UUID businessId,
                                                     @RequestParam String phone) {
        return booking.upcomingByPhone(businessId, phone);
    }

    @PostMapping("/appointments/{appointmentId}/cancel")
    public AppointmentResponse cancel(@PathVariable UUID businessId, @PathVariable UUID appointmentId) {
        return booking.cancel(businessId, appointmentId);
    }
}