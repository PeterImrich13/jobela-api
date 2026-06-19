package com.jobela.jobela_api.employer.dto.response.employer;

import com.jobela.jobela_api.common.enums.Industry;
import java.time.LocalDateTime;

public record EmployerResponse(

        Long id,

        Long userId,

        String companyName,

        String companyDescription,

        Industry industry,

        String website,

        String phone,

        String contactEmail,

        String city,

        String region,

        String country,

        String street,

        String streetNumber,

        String logoUrl,

        boolean verified,

        boolean profileVisible,

        boolean hiring,

        LocalDateTime createdAt,

        LocalDateTime updatedAt
) {
}
