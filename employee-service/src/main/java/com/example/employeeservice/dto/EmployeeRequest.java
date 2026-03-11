package com.example.employeeservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EmployeeRequest(
        @NotBlank(message = "Employee name is required")
        String name,
        @NotBlank(message = "Employee email is required")
        @Email(message = "Employee email must be valid")
        String email,
        @NotNull(message = "Company id is required")
        Long companyId
) {
}
