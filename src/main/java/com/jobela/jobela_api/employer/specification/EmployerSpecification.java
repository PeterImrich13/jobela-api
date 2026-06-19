package com.jobela.jobela_api.employer.specification;

import com.jobela.jobela_api.common.enums.Industry;
import org.springframework.data.jpa.domain.Specification;
import com.jobela.jobela_api.employer.entity.Employer;

public final class EmployerSpecification {

    private EmployerSpecification() {
    }

    public static Specification<Employer> profileVisible() {
        return (root, query, criteriaBuilder) ->
            criteriaBuilder.isTrue(root.get("profileVisible"));
    }

    public static Specification<Employer> search(String search) {
        return (root, query, criteriaBuilder) ->  {
            if (search == null || search.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            var pattern = "%" + search.toLowerCase().trim() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("companyName")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("companyDescription")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("city")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("region")), pattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("country")), pattern)
            );
        };
    }

    public static Specification<Employer> companyNameContains(String companyName) {
        return (root, query, criteriaBuilder) ->  {
            if (companyName == null || companyName.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            var pattern = "%" + companyName.toLowerCase().trim() + "%";

            return criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("companyName")),
                    pattern
            );
        };
    }

    public static Specification<Employer> countryEquals(String country) {
        return (root, query, criteriaBuilder) ->  {
            if (country == null || country.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("country")),
                    country.toLowerCase().trim()
            );
        };
    }

    public static Specification<Employer> regionEquals(String region) {
        return (root, query, criteriaBuilder) ->  {
            if (region == null || region.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("region")),
                    region.toLowerCase().trim()
            );
        };
    }

    public static Specification<Employer> cityEquals(String city) {
        return (root, query, criteriaBuilder) ->  {
            if (city == null || city.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("city")),
                    city.toLowerCase().trim()
            );
        };
    }

    public static Specification<Employer> industryEquals(Industry industry) {
        return (root, query, criteriaBuilder) ->  {
            if (industry == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(
                   root.get("industry"), industry);
        };
    }

    public static Specification<Employer> verifiedEquals(Boolean verified) {
        return (root, query, criteriaBuilder) ->  {
            if (verified == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(root.get("verified"), verified);
        };
    }

    public static Specification<Employer> hiringEquals(Boolean hiring) {
        return (root, query, criteriaBuilder) ->  {
            if (hiring == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(root.get("hiring"), hiring);
        };
    }
}
