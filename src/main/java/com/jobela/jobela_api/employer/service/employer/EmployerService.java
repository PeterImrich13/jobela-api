package com.jobela.jobela_api.employer.service.employer;

import com.jobela.jobela_api.employer.dto.request.employer.CreateEmployerRequest;
import com.jobela.jobela_api.employer.dto.request.employer.UpdateEmployerRequest;
import com.jobela.jobela_api.employer.dto.response.employer.EmployerResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployerService {
    EmployerResponse createEmployer(Long userId, CreateEmployerRequest request);
    EmployerResponse getEmployerById(Long employerId);
    EmployerResponse getEmployerByUserId(Long userId);
    Page<EmployerResponse> getAllEmployers(Pageable pageable);
    EmployerResponse updateEmployer(Long employerId, UpdateEmployerRequest request);
    void deleteEmployer(Long employerId);
}
