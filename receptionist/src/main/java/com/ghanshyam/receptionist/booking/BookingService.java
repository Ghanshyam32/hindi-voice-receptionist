package com.ghanshyam.receptionist.booking;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

import com.ghanshyam.receptionist.notify.AppointmentBookedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ghanshyam.receptionist.business.Business;
import com.ghanshyam.receptionist.business.BusinessRepository;
import com.ghanshyam.receptionist.catalog.ServiceItem;
import com.ghanshyam.receptionist.catalog.ServiceItemRepository;

@Service
public class BookingService {

    private final BusinessRepository businesses;
    private final ServiceItemRepository serviceItems;
    private final CustomerRepository customers;
    private final AppointmentRepository appointments;
    private final AvailabilityService availability;
    private final ApplicationEventPublisher events;

    public BookingService(BusinessRepository businesses,
                          ServiceItemRepository serviceItems,
                          CustomerRepository customers,
                          AppointmentRepository appointments,
                          AvailabilityService availability, ApplicationEventPublisher events) {
        this.businesses = businesses;
        this.serviceItems = serviceItems;
        this.customers = customers;
        this.appointments = appointments;
        this.availability = availability;
        this.events = events;
    }

    @Transactional
    public AppointmentResponse book(UUID businessId, BookAppointmentRequest req) {
        Business business = businesses.findById(businessId)
                .orElseThrow(() -> notFound("Business not found"));

        ServiceItem service = serviceItems.findById(req.serviceId())
                .filter(s -> s.getBusiness().getId().equals(businessId))
                .orElseThrow(() -> notFound("Service not found"));

        // Check 1 (Java): is this exact start time one of the free slots?
        // This covers: shop closed, outside working hours, already booked, too soon.
        ZoneId zone = ZoneId.of(business.getTimezone());
        LocalDate date = req.startsAt().atZoneSameInstant(zone).toLocalDate();

        boolean isFree = availability.freeSlots(businessId, date, service.getId())
                .stream()
                .anyMatch(slot -> slot.start().isEqual(req.startsAt()));

        if (!isFree) {
            throw conflict("SLOT_NOT_AVAILABLE: this time is not available");
        }

        // Find the customer by phone, or create a new one
        String phone = req.customerPhone().trim();
        Customer customer = customers.findByBusinessIdAndPhone(businessId, phone)
                .orElseGet(() -> customers.save(new Customer(business, req.customerName().trim(), phone)));

        Appointment appointment = new Appointment(
                business, service, customer,
                req.startsAt(),
                req.startsAt().plusMinutes(service.getDurationMin()));

        // Check 2 (database): the no_double_booking rule.
        // Catches the rare case where someone booked the same time a split second ago.
        try {
            appointments.saveAndFlush(appointment);
        } catch (DataIntegrityViolationException e) {
            throw conflict("SLOT_TAKEN: this time was just booked by someone else");
        }
        // Announce the booking. The WhatsApp message is sent only after this transaction commits.
        events.publishEvent(new AppointmentBookedEvent(
                customer.getName(),
                customer.getPhone(),
                business.getName(),
                service.getNameHi() != null ? service.getNameHi() : service.getName(),
                appointment.getStartsAt(),
                business.getTimezone()));

        return AppointmentResponse.from(appointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listForDay(UUID businessId, LocalDate date) {
        Business business = businesses.findById(businessId)
                .orElseThrow(() -> notFound("Business not found"));

        ZonedDateTime dayStart = date.atStartOfDay(ZoneId.of(business.getTimezone()));

        return appointments.findOverlapping(
                        businessId, AppointmentStatus.BOOKED,
                        dayStart.toOffsetDateTime(), dayStart.plusDays(1).toOffsetDateTime())
                .stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    @Transactional
    public AppointmentResponse cancel(UUID businessId, UUID appointmentId) {
        Appointment appointment = appointments.findById(appointmentId)
                .filter(a -> a.getBusiness().getId().equals(businessId))
                .orElseThrow(() -> notFound("Appointment not found"));

        appointment.cancel();   // no save() needed (see below)
        return AppointmentResponse.from(appointment);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> upcomingByPhone(UUID businessId, String phone) {
        return appointments.findUpcomingByPhone(
                        businessId, phone.trim(), AppointmentStatus.BOOKED, OffsetDateTime.now())
                .stream()
                .map(AppointmentResponse::from)
                .toList();
    }
}