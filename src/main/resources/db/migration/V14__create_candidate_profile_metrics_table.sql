CREATE TABLE candidate_profile_metrics (
    id BIGSERIAL PRIMARY KEY,
    candidate_id BIGINT NOT NULL UNIQUE,
    years_of_experience INTEGER,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_candidate_profile_metrics_candidate
        FOREIGN KEY (candidate_id)
        REFERENCES candidates(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_candidate_profile_metrics_years_of_experience
        CHECK (
            years_of_experience IS NULL
            OR years_of_experience >= 0
        )
    );

CREATE INDEX idx_candidate_profile_metrics_candidate_id
ON candidate_profile_metrics(candidate_id);