package com.example.employeeservice.service;

import com.example.employeeservice.client.CompanyClient;
import com.example.employeeservice.dto.CompanySummary;
import com.example.employeeservice.dto.EmployeeRequest;
import com.example.employeeservice.dto.EmployeeResponse;
import com.example.employeeservice.entity.Employee;
import com.example.employeeservice.exception.ResourceNotFoundException;
import com.example.employeeservice.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientException;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final CompanyClient companyClient;

    @Override
    public EmployeeResponse create(EmployeeRequest request) {
        CompanySummary company = companyClient.getCompanyById(request.companyId());

        Employee employee = Employee.builder()
                .name(request.name())
                .email(request.email())
                .companyId(company.id())
                .build();

        return mapToResponse(employeeRepository.save(Objects.requireNonNull(employee)), company);
    }

    @Override
    public EmployeeResponse getById(Long id) {
        Long employeeId = Objects.requireNonNull(id, "Employee id must not be null");
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        CompanySummary company = companyClient.getCompanyById(employee.getCompanyId());
        return mapToResponse(employee, company);
    }

    @Override
    public List<EmployeeResponse> getAll() {
        return employeeRepository.findAll()
                .stream()
                .map(employee -> {
                    CompanySummary company = null;
                    try {
                        company = companyClient.getCompanyById(employee.getCompanyId());
                    } catch (ResourceNotFoundException | WebClientException ignored) {
                        // Return employee data even if company lookup is unavailable.
                    }
                    return mapToResponse(employee, company);
                })
                .toList();
    }

    @Override
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Long employeeId = Objects.requireNonNull(id, "Employee id must not be null");
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        CompanySummary company = companyClient.getCompanyById(request.companyId());

        employee.setName(request.name());
        employee.setEmail(request.email());
        employee.setCompanyId(company.id());

        return mapToResponse(employeeRepository.save(employee), company);
    }

    @Override
    public void delete(Long id) {
        Long employeeId = Objects.requireNonNull(id, "Employee id must not be null");
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        employeeRepository.delete(Objects.requireNonNull(employee));
    }

    private EmployeeResponse mapToResponse(Employee employee, CompanySummary company) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getCompanyId(),
                company
        );
    }
}
