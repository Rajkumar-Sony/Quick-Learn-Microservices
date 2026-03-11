package com.example.employeeservice.client;

import com.example.employeeservice.dto.CompanySummary;
import com.example.employeeservice.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CompanyClient {

    private final WebClient webClient;

    @Value("${company.service.base-url}")
    private String companyServiceBaseUrl;

    public CompanySummary getCompanyById(Long companyId) {
        try {
            return Optional.ofNullable(
                            webClient.get()
                                    .uri(companyServiceBaseUrl + "/api/v1/companies/{companyId}", companyId)
                                    .retrieve()
                                    .onStatus(
                                            status -> status.value() == 404,
                                            response -> Mono.error(new ResourceNotFoundException("Company not found with id: " + companyId))
                                    )
                                    .bodyToMono(CompanySummary.class)
                                    .block()
                    )
                    .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
        } catch (ResourceNotFoundException ex) {
            throw new ResourceNotFoundException("Company not found with id: " + companyId);
        } catch (WebClientResponseException.NotFound ex) {
            throw new ResourceNotFoundException("Company not found with id: " + companyId);
        } catch (WebClientException ex) {
            throw new RuntimeException("Failed to fetch company with id: " + companyId, ex);
        }
    }
}
