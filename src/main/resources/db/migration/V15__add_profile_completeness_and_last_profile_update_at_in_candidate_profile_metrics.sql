ALTER TABLE candidate_profile_metrics
ADD COLUMN profile_completeness INTEGER;

ALTER TABLE candidate_profile_metrics
ADD COLUMN last_profile_update_at TIMESTAMP;

ALTER TABLE candidate_profile_metrics
ADD CONSTRAINT chk_candidate_profile_metrics_profile_completeness
CHECK (
    profile_completeness IS NULL
    OR (profile_completeness >= 0 AND profile_completeness <= 100)
);