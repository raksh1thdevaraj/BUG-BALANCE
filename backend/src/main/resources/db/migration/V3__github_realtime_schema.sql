-- Flyway Migration V3: Real-Time GitHub Repository Integration, Webhooks, and Research Predictions

CREATE TABLE IF NOT EXISTS github_repository (
    id BIGSERIAL PRIMARY KEY,
    owner VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    full_name VARCHAR(500) NOT NULL UNIQUE,
    url VARCHAR(500) NOT NULL,
    description TEXT,
    stars_count INT NOT NULL DEFAULT 0,
    open_issues_count INT NOT NULL DEFAULT 0,
    closed_issues_count INT NOT NULL DEFAULT 0,
    webhook_status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    last_synced_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS github_webhook_event (
    id BIGSERIAL PRIMARY KEY,
    event_id VARCHAR(100) NOT NULL UNIQUE,
    event_type VARCHAR(100) NOT NULL,
    repository_full_name VARCHAR(500) NOT NULL,
    issue_number INT,
    processed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS github_sync_history (
    id BIGSERIAL PRIMARY KEY,
    repository_id BIGINT NOT NULL REFERENCES github_repository(id) ON DELETE CASCADE,
    sync_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    issues_imported INT NOT NULL DEFAULT 0,
    issues_updated INT NOT NULL DEFAULT 0,
    error_message TEXT,
    started_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS triage_prediction_record (
    id BIGSERIAL PRIMARY KEY,
    issue_id BIGINT NOT NULL REFERENCES issue(id) ON DELETE CASCADE,
    predicted_developer_id BIGINT REFERENCES developer(id) ON DELETE SET NULL,
    actual_fixer_id BIGINT REFERENCES developer(id) ON DELETE SET NULL,
    confidence_score DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    is_correct BOOLEAN,
    prediction_timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    resolution_timestamp TIMESTAMP WITH TIME ZONE
);

CREATE INDEX IF NOT EXISTS idx_github_repo_full_name ON github_repository(full_name);
CREATE INDEX IF NOT EXISTS idx_webhook_event_id ON github_webhook_event(event_id);
CREATE INDEX IF NOT EXISTS idx_triage_pred_issue ON triage_prediction_record(issue_id);
