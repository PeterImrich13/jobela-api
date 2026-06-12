package com.jobela.jobela_api.candidate.specification;

import com.jobela.jobela_api.candidate.entity.Candidate;
import com.jobela.jobela_api.common.enums.*;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public final class CandidateSpecification {

    private CandidateSpecification() {

    }

    public static Specification<Candidate> profileVisible() {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.isTrue(root.get("profileVisible"));
    }

    public static Specification<Candidate> countryEquals(String country) {
        return (root, query, criteriaBuilder) -> {
            if (country == null || country.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("country")),
                    country.toLowerCase()
            );
        };
    }

    public static Specification<Candidate> cityEquals(String city) {
        return (root, query, criteriaBuilder) -> {
            if (city == null || city.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("city")),
                    city.toLowerCase()
            );
        };
    }

    public static Specification<Candidate> search(String search) {
        return (root, query, criteriaBuilder) -> {
            if (search == null || search.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            var pattern = "%" + search.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("lastName")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("headline")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("summary")), pattern)
            );
        };
    }

    public static Specification<Candidate> skillEquals(String skill) {
        return (root, query, criteriaBuilder) -> {
            if (skill == null || skill.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }
            var skillJoin = root.join("candidateSkills");

            return criteriaBuilder.equal(
                    criteriaBuilder.lower(skillJoin.get("skillName")),
                    skill.toLowerCase()
            );
        };
    }

    public static Specification<Candidate> languageEquals(String language) {
        return (root, query, criteriaBuilder) -> {
            if (language == null || language.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }
            var languageJoin = root.join("candidateLanguages");

            return criteriaBuilder.equal(
                    criteriaBuilder.lower(languageJoin.get("languageName")),
                    language.toLowerCase()
            );
        };
    }

    public static Specification<Candidate> openToWorkEquals(Boolean openToWork) {
        return (root, query, criteriaBuilder) -> {
            if (openToWork == null) {
                return criteriaBuilder.conjunction();
            }

            var preferenceJoin = root.join("candidatePreference");

            return criteriaBuilder.equal(
                    preferenceJoin.get("openToWork"),
                    openToWork
            );
        };
    }

    public static Specification<Candidate> targetPositionEquals(CandidateTargetPosition targetPosition) {
        return (root, query, criteriaBuilder) -> {
            if (targetPosition == null) {
                return criteriaBuilder.conjunction();
            }

            var preferenceJoin = root.join("candidatePreference");

            return criteriaBuilder.equal(
                    preferenceJoin.get("targetPosition"),
                    targetPosition
            );
        };
    }

    public static Specification<Candidate> languageLevelEquals(LanguageLevel level) {
        return (root, query, criteriaBuilder) -> {
            if (level == null) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }

            var languageJoin = root.join("candidateLanguages");

            return criteriaBuilder.equal(
                    languageJoin.get("level"),
                    level
            );
        };
    }

    public static Specification<Candidate> authorizationTypeEquals(AuthorizationType authorizationType) {
        return (root, query, criteriaBuilder) -> {
            if (authorizationType == null) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }

            var authorizationJoin = root.join("candidateWorkAuthorizations");

            return criteriaBuilder.equal(
                    authorizationJoin.get("authorizationType"),
                    authorizationType
            );
        };
    }

    public static Specification<Candidate> sponsorshipRequiredEquals(Boolean sponsorshipRequired) {
        return (root, query, criteriaBuilder) -> {
            if (sponsorshipRequired == null) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }

            var sponsorshipJoin = root.join("candidateWorkAuthorizations");

            return criteriaBuilder.equal(
                    sponsorshipJoin.get("sponsorshipRequired"),
                    sponsorshipRequired
            );
        };
    }

    public static Specification<Candidate> minAge(Integer minAge) {
        return (root, query, criteriaBuilder) -> {
            if (minAge == null) {
                return criteriaBuilder.conjunction();
            }

            var latestBirthDate = LocalDate.now().minusYears(minAge);

            return criteriaBuilder.lessThanOrEqualTo(
                    root.get("dateOfBirth"),
                    latestBirthDate
            );
        };
    }

    public static Specification<Candidate> maxAge(Integer maxAge) {
        return (root, query, criteriaBuilder) -> {
            if (maxAge == null) {
                return criteriaBuilder.conjunction();
            }

            var earliestBirthDate = LocalDate.now().minusYears(maxAge + 1).plusDays(1);

            return criteriaBuilder.greaterThanOrEqualTo(
                    root.get("dateOfBirth"),
                    earliestBirthDate
            );
        };
    }

    public static Specification<Candidate> regionEquals(String region) {
        return (root, query, criteriaBuilder) -> {
            if (region == null || region.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }

            var locationPreferenceJoin = root.join("candidateLocationPreferences");

            return criteriaBuilder.equal(
                    criteriaBuilder.lower(locationPreferenceJoin.get("region")),
                    region.toLowerCase()
            );
        };
    }

    public static Specification<Candidate> currentlyStudyingEquals(Boolean currentlyStudying) {
        return (root, query, criteriaBuilder) -> {
            if (currentlyStudying == null) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }

            var educationJoin = root.join("candidateEducations", JoinType.LEFT);

            if (Boolean.FALSE.equals(currentlyStudying)) {
                return criteriaBuilder.or(
                        criteriaBuilder.isFalse(educationJoin.get("currentlyStudying")),
                        criteriaBuilder.isNull(educationJoin.get("id"))
                );
            }
            return criteriaBuilder.isTrue(educationJoin.get("currentlyStudying"));
        };
    }

    public static Specification<Candidate> highestEducationLevelEquals(EducationLevel highestEducationLevel) {
        return (root, query, criteriaBuilder) -> {
            if (highestEducationLevel == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    root.get("highestEducationLevel"),
                    highestEducationLevel
            );
        };
    }

    public static Specification<Candidate> minYearsOfExperience(Integer minYearsOfExperience) {
        return (root, query, criteriaBuilder) -> {
            if (minYearsOfExperience == null) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }

            var metricsJoin = root.join("candidateProfileMetrics");

            return criteriaBuilder.greaterThanOrEqualTo(
                    metricsJoin.get("yearsOfExperience"),
                    minYearsOfExperience
            );
        };
    }

    public static Specification<Candidate> educationTypeEquals(EducationType educationType) {
        return (root, query, criteriaBuilder) -> {
            if (educationType == null) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }

            var educationJoin = root.join("candidateEducations");

            return criteriaBuilder.equal(
                    educationJoin.get("educationType"),
                    educationType
            );
        };
    }

    public static Specification<Candidate> fieldOfStudyContains(String fieldOfStudy) {
        return (root, query, criteriaBuilder) -> {
            if (fieldOfStudy == null || fieldOfStudy.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }

            var educationJoin = root.join("candidateEducations");

            var pattern = "%" + fieldOfStudy.toLowerCase() + "%";

            return criteriaBuilder.like(
                    criteriaBuilder.lower(educationJoin.get("fieldOfStudy")),
                    pattern
            );
        };
    }

    public static Specification<Candidate> degreeContains(String degree) {
        return (root, query, criteriaBuilder) -> {
            if (degree == null || degree.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }

            var educationJoin = root.join("candidateEducations");

            var pattern = "%" + degree.toLowerCase() + "%";

            return criteriaBuilder.like(
                    criteriaBuilder.lower(educationJoin.get("degree")),
                    pattern
            );
        };
    }

    public static Specification<Candidate> desiredSalaryMin(Integer desiredSalaryMin) {
        return (root, query, criteriaBuilder) -> {
            if (desiredSalaryMin == null) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }

            var preferenceJoin = root.join("candidatePreference");

            return criteriaBuilder.greaterThanOrEqualTo(
                    preferenceJoin.get("desiredSalaryMin"),
                    desiredSalaryMin
            );
        };
    }

    public static Specification<Candidate> desiredSalaryMax(Integer desiredSalaryMax) {
        return (root, query, criteriaBuilder) -> {
            if (desiredSalaryMax == null) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }

            var preferenceJoin = root.join("candidatePreference");

            return criteriaBuilder.lessThanOrEqualTo(
                    preferenceJoin.get("desiredSalaryMax"),
                    desiredSalaryMax
            );
        };
    }

    public static Specification<Candidate> salaryCurrencyEquals(Currency salaryCurrency) {
        return (root, query, criteriaBuilder) -> {
            if (salaryCurrency == null) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }
            var preferenceJoin = root.join("candidatePreference");

            return criteriaBuilder.equal(
                    preferenceJoin.get("salaryCurrency"),
                    salaryCurrency
            );
        };
    }

    public static Specification<Candidate> availabilityDate(LocalDate availabilityDate) {
        return (root, query, criteriaBuilder) -> {
            if (availabilityDate == null) {
                return criteriaBuilder.conjunction();
            }

            if (query != null) {
                query.distinct(true);
            }

            var preferenceJoin = root.join("candidatePreference");

            return criteriaBuilder.equal(
                    preferenceJoin.get("availabilityDate"),
                    availabilityDate
            );
        };
    }
}
