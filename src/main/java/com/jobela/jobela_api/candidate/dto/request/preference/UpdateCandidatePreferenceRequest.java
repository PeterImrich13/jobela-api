package com.jobela.jobela_api.candidate.dto.request.preference;

import com.jobela.jobela_api.common.enums.CandidateTargetPosition;
import com.jobela.jobela_api.common.enums.Currency;

import java.time.LocalDate;

public record UpdateCandidatePreferenceRequest(
        CandidateTargetPosition targetPosition,

        Integer desiredSalaryMin,

        Integer desiredSalaryMax,

        Currency salaryCurrency,

        Boolean openToWork,

        LocalDate availabilityDate,

        Boolean relocationPreference
) {
}
