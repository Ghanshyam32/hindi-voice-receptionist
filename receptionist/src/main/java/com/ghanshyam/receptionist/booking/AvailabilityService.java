package com.ghanshyam.receptionist.booking;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ghanshyam.receptionist.business.Business;
import com.ghanshyam.receptionist.business.BusinessRepository;
import com.ghanshyam.receptionist.catalog.ServiceItem;
import com.ghanshyam.receptionist.catalog.ServiceItemRepository;
import com.ghanshyam.receptionist.schedule.WorkingHoursRepository;

@Service
public class AvailabilityService {

    private static final int STEP_MIN = 15;            // offer times every 15 minutes
    private static final int MIN_NOTICE_MIN = 30;      // "today" bookings need 30 minutes' notice

    private final BusinessRepository businesses;
    private final ServiceItemRepository serviceItems;
    private final WorkingHoursRepository workingHours;
    private final AppointmentRepository appointments;

    public AvailabilityService(BusinessRepository businesses,
                               ServiceItemRepository serviceItems,
                               WorkingHoursRepository workingHours, AppointmentRepository appointments) {
        this.businesses = businesses;
        this.serviceItems = serviceItems;
        this.workingHours = workingHours;
        this.appointments = appointments;
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> freeSlots(UUID businessId, LocalDate date, UUID serviceId) {
        // 1. Load the business and the service (404 if wrong)
        Business business = businesses.findById(businessId)
                .orElseThrow(() -> notFound("Business not found"));

        ServiceItem service = serviceItems.findById(serviceId)
                .filter(s -> s.getBusiness().getId().equals(businessId))   // service must belong to THIS business
                .filter(ServiceItem::isActive)
                .orElseThrow(() -> notFound("Service not found"));

        // 2. Work out "now" in the SHOP's timezone (not the server's)
        ZoneId zone = ZoneId.of(business.getTimezone());
        ZonedDateTime now = ZonedDateTime.now(zone);

        if (date.isBefore(now.toLocalDate())) {
            return List.of();   // past date → nothing to offer
        }

        LocalTime earliestStart = date.equals(now.toLocalDate())
                ? now.toLocalTime().plusMinutes(MIN_NOTICE_MIN)   // today → only after now + 30 min
                : LocalTime.MIN;                                   // future day → any time

        // 3. Load the opening windows for that weekday
        List<TimeWindow> windows = workingHours
                .findByBusinessIdAndDayOfWeekOrderByOpenTimeAsc(businessId, date.getDayOfWeek().getValue())
                .stream()
                .map(w -> new TimeWindow(w.getOpenTime(), w.getCloseTime()))
                .toList();

        // 4. Do the math
        List<LocalTime> starts = SlotCalculator.freeStartTimes(
                windows, service.getDurationMin(), STEP_MIN, earliestStart);

        // 5. Turn "10:00 on that date in Asia/Kolkata" into full date-time values
//        return starts.stream()
//                .map(start -> {
//                    ZonedDateTime from = date.atTime(start).atZone(zone);
//                    ZonedDateTime to = from.plusMinutes(service.getDurationMin());
//                    return new SlotResponse(from.toOffsetDateTime(), to.toOffsetDateTime());
//                })
//                .toList();
        // 5. Turn start times into full date-time slots
        List<SlotResponse> slots = starts.stream()
                .map(start -> {
                    ZonedDateTime from = date.atTime(start).atZone(zone);
                    ZonedDateTime to = from.plusMinutes(service.getDurationMin());
                    return new SlotResponse(from.toOffsetDateTime(), to.toOffsetDateTime());
                })
                .toList();

        // 6. Load this day's bookings and remove any slot that overlaps one
        ZonedDateTime dayStart = date.atStartOfDay(zone);
        List<Appointment> booked = appointments.findOverlapping(
                businessId, AppointmentStatus.BOOKED,
                dayStart.toOffsetDateTime(), dayStart.plusDays(1).toOffsetDateTime());

        return slots.stream()
                .filter(slot -> booked.stream().noneMatch(a ->
                        a.getStartsAt().isBefore(slot.end()) && slot.start().isBefore(a.getEndsAt())))
                .toList();
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}