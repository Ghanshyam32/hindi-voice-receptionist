package com.ghanshyam.receptionist.booking;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/businesses/{businessId}/appointments")
public class BookingController {

    private final BookingService booking;

    public BookingController(BookingService booking) {
        this.booking = booking;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse book(@PathVariable UUID businessId,
                                    @Valid @RequestBody BookAppointmentRequest request) {
        return booking.book(businessId, request);
    }

    @GetMapping
    public List<AppointmentResponse> listForDay(@PathVariable UUID businessId,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return booking.listForDay(businessId, date);
    }

    @PostMapping("/{appointmentId}/cancel")
    public AppointmentResponse cancel(@PathVariable UUID businessId, @PathVariable UUID appointmentId) {
        return booking.cancel(businessId, appointmentId);
    }
}