package com.ghanshyam.receptionist.business;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.*;

@Entity                      // "this class is a database table"
@Table(name = "business")    // the exact table name
public class Business {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)  // Java creates the random UUID
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String phone;

    @Column(columnDefinition = "TEXT")  // matches TEXT in our SQL
    private String address;

    @Column(nullable = false)
    private String timezone;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;   // OffsetDateTime = date + time + timezone → matches TIMESTAMPTZ

    // JPA needs an empty constructor to build objects from database rows
    protected Business() {
    }

    public Business(String name, String phone, String address) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.timezone = "Asia/Kolkata";
    }

    @PrePersist   // runs automatically just before the row is inserted
    void onCreate() {
        this.createdAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getTimezone() { return timezone; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}