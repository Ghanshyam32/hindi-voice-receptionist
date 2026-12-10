package com.ghanshyam.receptionist.schedule;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

import com.ghanshyam.receptionist.business.Business;

import jakarta.persistence.*;

@Entity
@Table(name = "working_hours")
public class WorkingHours {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id")
    private Business business;

    @Column(name = "day_of_week", nullable = false)
    private int dayOfWeek;          // stored as 1..7 in the database

    @Column(name = "open_time", nullable = false)
    private LocalTime openTime;     // LocalTime = clock time only, matches SQL TIME

    @Column(name = "close_time", nullable = false)
    private LocalTime closeTime;

    protected WorkingHours() {
    }

    public WorkingHours(Business business, DayOfWeek day, LocalTime openTime, LocalTime closeTime) {
        this.business = business;
        this.dayOfWeek = day.getValue();   // MONDAY → 1
        this.openTime = openTime;
        this.closeTime = closeTime;
    }

    public UUID getId() { return id; }
    public DayOfWeek getDayOfWeek() { return DayOfWeek.of(dayOfWeek); }   // 1 → MONDAY
    public LocalTime getOpenTime() { return openTime; }
    public LocalTime getCloseTime() { return closeTime; }
}