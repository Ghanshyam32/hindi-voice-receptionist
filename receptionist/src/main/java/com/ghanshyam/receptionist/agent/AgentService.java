package com.ghanshyam.receptionist.agent;

import java.time.DayOfWeek;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ghanshyam.receptionist.business.Business;
import com.ghanshyam.receptionist.business.BusinessRepository;
import com.ghanshyam.receptionist.catalog.CatalogService;
import com.ghanshyam.receptionist.schedule.ScheduleService;

@Service
public class AgentService {

    private static final Map<DayOfWeek, String> WEEKDAY_HI = Map.of(
            DayOfWeek.MONDAY, "सोमवार",
            DayOfWeek.TUESDAY, "मंगलवार",
            DayOfWeek.WEDNESDAY, "बुधवार",
            DayOfWeek.THURSDAY, "गुरुवार",
            DayOfWeek.FRIDAY, "शुक्रवार",
            DayOfWeek.SATURDAY, "शनिवार",
            DayOfWeek.SUNDAY, "रविवार");

    private final BusinessRepository businesses;
    private final CatalogService catalog;
    private final ScheduleService schedule;

    public AgentService(BusinessRepository businesses, CatalogService catalog, ScheduleService schedule) {
        this.businesses = businesses;
        this.catalog = catalog;
        this.schedule = schedule;
    }

    @Transactional(readOnly = true)
    public AgentContextResponse context(UUID businessId) {
        Business b = businesses.findById(businessId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found"));

        // "Now" at the SHOP, so the AI knows what today and tomorrow mean there
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of(b.getTimezone()));

        return new AgentContextResponse(
                b.getId(),
                b.getName(),
                b.getAddress(),
                b.getPhone(),
                b.getTimezone(),
                now.toLocalDate(),
                now.getDayOfWeek().name(),
                WEEKDAY_HI.get(now.getDayOfWeek()),
                now.toLocalTime().withSecond(0).withNano(0),
                catalog.list(businessId),
                schedule.list(businessId));
    }
}