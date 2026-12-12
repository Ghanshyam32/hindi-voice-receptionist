package com.ghanshyam.receptionist.booking;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.ghanshyam.receptionist.business.Business;
import com.ghanshyam.receptionist.catalog.ServiceItem;

import jakarta.persistence.*;

@Entity
@Table(name = "appointment")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id")
    private Business business;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_item_id")
    private ServiceItem service;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "starts_at", nullable = false)
    private OffsetDateTime startsAt;

    @Column(name = "ends_at", nullable = false)
    private OffsetDateTime endsAt;

    @Enumerated(EnumType.STRING)   // store "BOOKED" as text, not as a number
    @Column(nullable = false)
    private AppointmentStatus status;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected Appointment() {
    }

    public Appointment(Business business, ServiceItem service, Customer customer,
                       OffsetDateTime startsAt, OffsetDateTime endsAt) {
        this.business = business;
        this.service = service;
        this.customer = customer;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.status = AppointmentStatus.BOOKED;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = OffsetDateTime.now();
    }

    public void cancel() {
        this.status = AppointmentStatus.CANCELLED;
    }

    public UUID getId() { return id; }
    public Business getBusiness() { return business; }
    public ServiceItem getService() { return service; }
    public Customer getCustomer() { return customer; }
    public OffsetDateTime getStartsAt() { return startsAt; }
    public OffsetDateTime getEndsAt() { return endsAt; }
    public AppointmentStatus getStatus() { return status; }
}