package com.ghanshyam.receptionist.auth;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.ghanshyam.receptionist.business.Business;

import jakarta.persistence.*;

@Entity
@Table(name = "owner_user")
public class OwnerUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id")
    private Business business;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected OwnerUser() {
    }

    public OwnerUser(Business business, String email, String passwordHash) {
        this.business = business;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public Business getBusiness() { return business; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}