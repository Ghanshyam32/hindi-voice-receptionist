package com.ghanshyam.receptionist.catalog;

import jakarta.validation.constraints.*;

public record CreateServiceItemRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 100) String nameHi,
        @Min(5) @Max(480) int durationMin,
        @Min(0) int priceInr
) {
}