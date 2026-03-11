package com.example.employeeservice.client;

import com.example.employeeservice.dto.CompanySummary;
import com.example.employeeservice.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.URI;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CompanyClient {

    private final RestClient restClient;

    @Value("${company.service.base-url}")
    private String companyServiceBaseUrl;

    public CompanySummary getCompanyById(Long companyId) {
        URI uri = Objects.requireNonNull(URI.create(companyServiceBaseUrl + "/api/v1/companies/" + companyId));
        RequestEntity<Void> requestEntity = RequestEntity.get(uri).build();

        try {
            ResponseEntity<CompanySummary> response = restClient.method(Objects.requireNonNull(requestEntity.getMethod(), "HTTP method must not be null"))
                    .uri(Objects.requireNonNull(requestEntity.getUrl()))
                    .headers(headers -> headers.addAll(requestEntity.getHeaders()))
                    .retrieve()
                    .toEntity(CompanySummary.class);

            return Optional.ofNullable(response)
                    .map(ResponseEntity::getBody)
                    .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                throw new ResourceNotFoundException("Company not found with id: " + companyId);
            }
            throw ex;
        }
    }
}
