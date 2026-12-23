package com.ghanshyam.receptionist.auth;

import java.util.UUID;

/** What we know about the logged-in owner, read from their token. */
public record OwnerPrincipal(UUID userId, UUID businessId) {
}