package com.ghanshyam.receptionist.business;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateBusinessRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 20) String phone,
        String address
) {
}