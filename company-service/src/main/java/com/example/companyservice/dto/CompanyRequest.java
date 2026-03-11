package com.example.companyservice.dto;

import jakarta.validation.constraints.NotBlank;

public record CompanyRequest(
        @NotBlank(message = "Company name is required")
        String name,
        @NotBlank(message = "Company address is required")
        String address
) {
}
