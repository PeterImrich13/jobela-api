package com.jobela.jobela_api.candidate.service.metrics;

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
    public void recalculateYearsOfExperience(Long candidateId) {
        log.info("Recalculating years of experience for candidateId={}", candidateId);

        var candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new CandidateNotFoundException(
                        "Candidate not found for candidateId: " + candidateId));

        var experiences = candidateWorkExperienceRepository.findAllByCandidateId(candidateId);

        var totalMonths = calculateTotalExperienceMonths(experiences);

        var yearsOfExperience = totalMonths / 12;

        var metrics = candidateProfileMetricsRepository.findByCandidateId(candidateId)
                .orElseGet(() -> CandidateProfileMetrics.builder()
                        .candidate(candidate)
                        .build());

        metrics.setYearsOfExperience(yearsOfExperience);

        candidateProfileMetricsRepository.save(metrics);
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
