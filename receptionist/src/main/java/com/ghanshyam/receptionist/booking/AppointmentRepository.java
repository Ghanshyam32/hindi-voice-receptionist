package com.ghanshyam.receptionist.booking;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    // Appointments that overlap the time range [from, to): same overlap formula again
    @Query("""
            select a from Appointment a
            where a.business.id = :businessId
              and a.status = :status
              and a.startsAt < :to
              and a.endsAt > :from
            order by a.startsAt
            """)
    List<Appointment> findOverlapping(@Param("businessId") UUID businessId,
                                      @Param("status") AppointmentStatus status,
                                      @Param("from") OffsetDateTime from,
                                      @Param("to") OffsetDateTime to);

    @Query("""
            select a from Appointment a
            where a.business.id = :businessId
              and a.customer.phone = :phone
              and a.status = :status
              and a.startsAt > :now
            order by a.startsAt
            """)
    List<Appointment> findUpcomingByPhone(@Param("businessId") UUID businessId,
                                          @Param("phone") String phone,
                                          @Param("status") AppointmentStatus status,
                                          @Param("now") OffsetDateTime now);
}