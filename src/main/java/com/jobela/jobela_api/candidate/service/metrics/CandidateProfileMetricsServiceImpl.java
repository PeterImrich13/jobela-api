package com.jobela.jobela_api.candidate.service.metrics;

import com.jobela.jobela_api.candidate.entity.Candidate;
import com.jobela.jobela_api.candidate.entity.CandidateProfileMetrics;
import com.jobela.jobela_api.candidate.entity.CandidateWorkExperience;
import com.jobela.jobela_api.candidate.repository.CandidateProfileMetricsRepository;
import com.jobela.jobela_api.candidate.repository.CandidateRepository;
import com.jobela.jobela_api.candidate.repository.CandidateWorkExperienceRepository;
import com.jobela.jobela_api.common.exception.CandidateNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CandidateProfileMetricsServiceImpl implements CandidateProfileMetricsService {

    private final CandidateRepository candidateRepository;
    private final CandidateWorkExperienceRepository candidateWorkExperienceRepository;
    private final CandidateProfileMetricsRepository candidateProfileMetricsRepository;

    @Override
    public void recalculateMetrics(Long candidateId) {
        log.info("Recalculating years of experience for candidateId={}", candidateId);

        var candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new CandidateNotFoundException(
                        "Candidate not found for candidateId: " + candidateId));

        var experiences = candidateWorkExperienceRepository.findAllByCandidateId(candidateId);

        var totalMonths = calculateTotalExperienceMonths(experiences);

        var yearsOfExperience = totalMonths / 12;
        var profileCompleteness = calculateProfileCompleteness(candidate);

        var metrics = candidateProfileMetricsRepository.findByCandidateId(candidateId)
                .orElseGet(() -> CandidateProfileMetrics.builder()
                        .candidate(candidate)
                        .build());

        metrics.setYearsOfExperience(yearsOfExperience);
        metrics.setProfileCompleteness(profileCompleteness);
        metrics.setLastProfileUpdateAt(LocalDateTime.now());

        candidateProfileMetricsRepository.save(metrics);
    }

    private int calculateProfileCompleteness(Candidate candidate) {
        var score = 0;

        if (hasBasicCandidateData(candidate)) {
            score += 25;
        }

        if (candidate.getCandidatePreference() != null) {
            score += 15;
        }

        if (candidate.getCandidateWorkExperiences() != null && !candidate.getCandidateWorkExperiences().isEmpty()) {
            score += 20;
        }

        if (candidate.getCandidateSkills() != null && !candidate.getCandidateSkills().isEmpty()) {
            score += 15;
        }

        if (candidate.getCandidateLanguages() != null && !candidate.getCandidateLanguages().isEmpty()) {
            score += 10;
        }

        if (candidate.getCandidateEducations() != null && !candidate.getCandidateEducations().isEmpty()) {
            score += 10;
        }

        if (candidate.getCandidateWorkAuthorizations() != null && !candidate.getCandidateWorkAuthorizations().isEmpty()) {
            score += 5;
        }

        return score;
    }

    private boolean hasBasicCandidateData(Candidate candidate) {
        return hasText(candidate.getFirstName())
                && hasText(candidate.getLastName())
                && hasText(candidate.getCity())
                && hasText (candidate.getCountry())
                && hasText(candidate.getHeadline())
                && hasText(candidate.getSummary());
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private int calculateTotalExperienceMonths(List<CandidateWorkExperience> experiences) {
        var ranges = experiences.stream()
                .map(this::toDateRange)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(DateRange::start))
                .toList();

        if (ranges.isEmpty()) {
            return 0;
        }

        var mergedRanges = mergeOverlappingRanges(ranges);

        return mergedRanges.stream()
                .mapToInt(this::calculateMonths)
                .sum();
    }

    private DateRange toDateRange(CandidateWorkExperience experience) {
        var startDate = experience.getStartDate();

        var endDate = experience.isCurrentlyWorking()
                ? LocalDate.now()
                : experience.getEndDate();

        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            return null;
        }

        return new DateRange(startDate, endDate);
    }

    private List<DateRange> mergeOverlappingRanges(List<DateRange> ranges) {
        var mergedRanges = new ArrayList<DateRange>();

        var currentStart = ranges.getFirst().start();
        var currentEnd = ranges.getFirst().end();

        for (int i = 1; i < ranges.size(); i++) {
            var range = ranges.get(i);

            if (!range.start().isAfter(currentEnd)) {
                if (range.end().isAfter(currentEnd)) {
                    currentEnd = range.end();
                }
            } else {
                mergedRanges.add(new DateRange(currentStart, currentEnd));
                currentStart = range.start();
                currentEnd = range.end();
            }
        }

        mergedRanges.add(new DateRange(currentStart, currentEnd));

        return mergedRanges;
    }

    private int calculateMonths(DateRange range) {


        return (int) ChronoUnit.MONTHS.between(range.start(), range.end());
    }

    private record DateRange(LocalDate start, LocalDate end) {

    }
}
