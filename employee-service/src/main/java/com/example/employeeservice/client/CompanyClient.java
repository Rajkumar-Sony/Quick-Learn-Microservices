package com.example.employeeservice.client;

import com.example.employeeservice.dto.CompanySummary;
import com.example.employeeservice.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CompanyClient {

    private final RestTemplate restTemplate;

    @Value("${company.service.base-url}")
    private String companyServiceBaseUrl;

    public CompanySummary getCompanyById(Long companyId) {
        String url = companyServiceBaseUrl + "/api/v1/companies/{companyId}";

        try {
            ResponseEntity<CompanySummary> response = restTemplate.getForEntity(url, CompanySummary.class, companyId);

            return Optional.ofNullable(response)
                    .map(ResponseEntity::getBody)
                    .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Company not found with id: " + companyId);
        } catch (RestClientException ex) {
            throw new RuntimeException("Failed to fetch company with id: " + companyId, ex);
        }
    }
}
