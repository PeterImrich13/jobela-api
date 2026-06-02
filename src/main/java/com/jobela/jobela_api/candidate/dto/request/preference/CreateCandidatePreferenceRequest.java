package com.jobela.jobela_api.candidate.dto.request.preference;

import com.jobela.jobela_api.common.enums.CandidateTargetPosition;
import com.jobela.jobela_api.common.enums.Currency;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateCandidatePreferenceRequest(

        @NotNull(message = "Target position cannot be null")
        CandidateTargetPosition targetPosition,

        Integer desiredSalaryMin,

        Integer desiredSalaryMax,

        Currency salaryCurrency,

        @NotNull
        Boolean openToWork,

        LocalDate availabilityDate,

        @NotNull
        Boolean relocationPreference
) {
}
