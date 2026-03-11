package com.example.companyservice.service;

import com.example.companyservice.dto.CompanyRequest;
import com.example.companyservice.dto.CompanyResponse;
import com.example.companyservice.entity.Company;
import com.example.companyservice.exception.ResourceNotFoundException;
import com.example.companyservice.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;

    @Override
    public CompanyResponse create(CompanyRequest request) {
        Company company = Company.builder()
                .name(request.name())
                .address(request.address())
                .build();

        return mapToResponse(companyRepository.save(Objects.requireNonNull(company)));
    }

    @Override
    public CompanyResponse getById(Long id) {
        Long companyId = Objects.requireNonNull(id, "Company id must not be null");
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        return mapToResponse(company);
    }

    @Override
    public List<CompanyResponse> getAll() {
        return companyRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public CompanyResponse update(Long id, CompanyRequest request) {
        Long companyId = Objects.requireNonNull(id, "Company id must not be null");
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));

        company.setName(request.name());
        company.setAddress(request.address());

        return mapToResponse(companyRepository.save(company));
    }

    @Override
    public void delete(Long id) {
        Long companyId = Objects.requireNonNull(id, "Company id must not be null");
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        companyRepository.delete(Objects.requireNonNull(company));
    }

    private CompanyResponse mapToResponse(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getAddress()
        );
    }
}
