package com.jobela.jobela_api.employer.service.profile;

import com.jobela.jobela_api.common.exception.EmployerNotFoundException;
import com.jobela.jobela_api.common.pagination.PaginationUtils;
import com.jobela.jobela_api.common.sort.EmployerPublicProfileSortFields;
import com.jobela.jobela_api.employer.dto.request.profile.EmployerPublicProfileSearchCriteria;
import com.jobela.jobela_api.employer.dto.response.profile.EmployerPublicProfileResponse;
import com.jobela.jobela_api.employer.entity.Employer;
import com.jobela.jobela_api.employer.mapper.EmployerMapper;
import com.jobela.jobela_api.employer.repository.EmployerRepository;
import com.jobela.jobela_api.employer.specification.EmployerSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployerPublicProfileServiceImpl implements EmployerPublicProfileService {

    private final EmployerRepository employerRepository;
    private final EmployerMapper employerMapper;

    @Override
    public EmployerPublicProfileResponse getEmployerPublicProfile(Long employerId) {
        log.info("Fetching public employer profile for employerId={}", employerId);

        var employer = getEmployerOrThrow(employerId);

        if (!employer.isProfileVisible()) {
            throw new EmployerNotFoundException("Employer not found for id: " + employerId);
        }

        return employerMapper.toPublicProfileResponse(employer);
    }

    @Override
    public Page<EmployerPublicProfileResponse> getAllEmployerPublicProfiles(
            EmployerPublicProfileSearchCriteria criteria,
            Pageable pageable) {
        log.info("Fetching all public employer profiles with pagination");

        PaginationUtils.validatePageable(pageable, EmployerPublicProfileSortFields.ALLOWED);

        var specification = EmployerSpecification.profileVisible()
                .and(EmployerSpecification.search(criteria.search()))
                .and(EmployerSpecification.companyNameContains(criteria.companyName()))
                .and(EmployerSpecification.countryEquals(criteria.country()))
                .and(EmployerSpecification.regionEquals(criteria.region()))
                .and(EmployerSpecification.cityEquals(criteria.city()))
                .and(EmployerSpecification.industryEquals(criteria.industry()))
                .and(EmployerSpecification.verifiedEquals(criteria.verified()))
                .and(EmployerSpecification.hiringEquals(criteria.hiring()));

        return employerRepository.findAll(specification, pageable)
                .map(employerMapper::toPublicProfileResponse);
    }

    private Employer getEmployerOrThrow(Long employerId) {
        return employerRepository.findById(employerId)
                .orElseThrow(() -> new EmployerNotFoundException("Employer not found for id: " + employerId));
    }
}
