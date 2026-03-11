package com.example.employeeservice.dto;

public record EmployeeResponse(
        Long id,
        String name,
        String email,
        Long companyId,
        CompanySummary company
) {
}
