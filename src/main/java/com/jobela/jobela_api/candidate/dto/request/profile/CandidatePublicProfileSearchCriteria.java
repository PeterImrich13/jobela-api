package com.jobela.jobela_api.candidate.dto.request.profile;

import com.jobela.jobela_api.common.enums.*;

import java.time.LocalDate;

public record CandidatePublicProfileSearchCriteria(
        String country,
        String city,
        String search,
        String skill,
        String language,
        Boolean openToWork,
        CandidateTargetPosition targetPosition,
        LanguageLevel level,
        AuthorizationType authorizationType,
        Boolean sponsorshipRequired,
        Integer minAge,
        Integer maxAge,
        String region,
        Boolean currentlyStudying,
        EducationLevel highestEducationLevel,
        Integer minYearsOfExperience,
        EducationType educationType,
        String fieldOfStudy,
        String degree,
        Integer desiredSalaryMin,
        Integer desiredSalaryMax,
        Currency salaryCurrency,
        LocalDate availabilityDate
) {
}
