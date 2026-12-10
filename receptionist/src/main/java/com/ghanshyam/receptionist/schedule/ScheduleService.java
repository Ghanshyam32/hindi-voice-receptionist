package com.ghanshyam.receptionist.schedule;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ghanshyam.receptionist.business.Business;
import com.ghanshyam.receptionist.business.BusinessRepository;

@Service
public class ScheduleService {

    private final WorkingHoursRepository workingHours;
    private final BusinessRepository businesses;

    public ScheduleService(WorkingHoursRepository workingHours, BusinessRepository businesses) {
        this.workingHours = workingHours;
        this.businesses = businesses;
    }

    @Transactional
    public List<WorkingHoursSlot> replaceWeek(UUID businessId, SetWorkingHoursRequest request) {
        Business business = businesses.findById(businessId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found"));

        validate(request.hours());

        // Remove the old timetable, then save the new one.
        // @Transactional makes both happen together: if saving fails, the old timetable is NOT lost.
        workingHours.deleteByBusinessId(businessId);

        List<WorkingHours> rows = request.hours().stream()
                .map(s -> new WorkingHours(business, s.dayOfWeek(), s.openTime(), s.closeTime()))
                .toList();
        workingHours.saveAll(rows);

        return list(businessId);
    }

    @Transactional(readOnly = true)
    public List<WorkingHoursSlot> list(UUID businessId) {
        if (!businesses.existsById(businessId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found");
        }
        return workingHours.findByBusinessIdOrderByDayOfWeekAscOpenTimeAsc(businessId)
                .stream()
                .map(WorkingHoursSlot::from)
                .toList();
    }

    /** Checks the timetable makes sense before we save anything. */
    private void validate(List<WorkingHoursSlot> slots) {
        for (WorkingHoursSlot a : slots) {
            // Rule 1: closing time must be after opening time
            if (!a.closeTime().isAfter(a.openTime())) {
                throw bad(a.dayOfWeek() + ": close time must be after open time");
            }
            // Rule 2: two windows on the same day must not overlap
            for (WorkingHoursSlot b : slots) {
                boolean sameDay = a.dayOfWeek() == b.dayOfWeek();
                boolean overlap = a.openTime().isBefore(b.closeTime()) && b.openTime().isBefore(a.closeTime());
                if (a != b && sameDay && overlap) {
                    throw bad(a.dayOfWeek() + ": opening windows overlap");
                }
            }
        }
    }

    private ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}