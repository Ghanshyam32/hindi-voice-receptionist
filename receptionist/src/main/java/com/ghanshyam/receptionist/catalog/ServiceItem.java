package com.ghanshyam.receptionist.catalog;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.ghanshyam.receptionist.business.Business;

import jakarta.persistence.*;

@Entity
@Table(name = "service_item")
public class ServiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Many services belong to one business
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id")
    private Business business;

    @Column(nullable = false)
    private String name;

    @Column(name = "name_hi")
    private String nameHi;

    @Column(name = "duration_min", nullable = false)
    private int durationMin;

    @Column(name = "price_inr", nullable = false)
    private int priceInr;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected ServiceItem() {
    }

    public ServiceItem(Business business, String name, String nameHi, int durationMin, int priceInr) {
        this.business = business;
        this.name = name;
        this.nameHi = nameHi;
        this.durationMin = durationMin;
        this.priceInr = priceInr;
        this.active = true;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public Business getBusiness() { return business; }
    public String getName() { return name; }
    public String getNameHi() { return nameHi; }
    public int getDurationMin() { return durationMin; }
    public int getPriceInr() { return priceInr; }
    public boolean isActive() { return active; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}