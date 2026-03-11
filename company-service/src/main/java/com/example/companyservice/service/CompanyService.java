package com.example.companyservice.service;

import com.example.companyservice.dto.CompanyRequest;
import com.example.companyservice.dto.CompanyResponse;

import java.util.List;

public interface CompanyService {

    CompanyResponse create(CompanyRequest request);

    CompanyResponse getById(Long id);

    List<CompanyResponse> getAll();

    CompanyResponse update(Long id, CompanyRequest request);

    void delete(Long id);
}
