package com.jobela.jobela_api.employer.dto.request.profile;

import com.jobela.jobela_api.common.enums.Industry;

public record EmployerPublicProfileSearchCriteria(

        String search,
        String companyName,
        String country,
        String region,
        String city,
        Industry industry,
        Boolean verified,
        Boolean hiring
) {
}
