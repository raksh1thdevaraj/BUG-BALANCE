-- Flyway Migration V2: Phase 6 Schema Extensions (Dataset Management & Model Versioning)

CREATE TABLE IF NOT EXISTS dataset (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    source_type VARCHAR(50) NOT NULL,
    repository_url VARCHAR(500),
    total_records INT NOT NULL DEFAULT 0,
    valid_records INT NOT NULL DEFAULT 0,
    quality_score DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS dataset_record (
    id BIGSERIAL PRIMARY KEY,
    dataset_id BIGINT NOT NULL REFERENCES dataset(id) ON DELETE CASCADE,
    external_id VARCHAR(100) NOT NULL,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    component VARCHAR(100),
    priority VARCHAR(50),
    severity VARCHAR(50),
    status VARCHAR(50),
    assignee VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE,
    closed_at TIMESTAMP WITH TIME ZONE,
    is_valid BOOLEAN NOT NULL DEFAULT TRUE,
    rejection_reason VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS model_version (
    id BIGSERIAL PRIMARY KEY,
    dataset_id BIGINT REFERENCES dataset(id) ON DELETE SET NULL,
    name VARCHAR(255) NOT NULL,
    version VARCHAR(50) NOT NULL,
    algorithm_type VARCHAR(50) NOT NULL,
    training_size INT NOT NULL DEFAULT 0,
    test_size INT NOT NULL DEFAULT 0,
    top1_accuracy DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    top3_accuracy DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    top5_accuracy DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    f1_score DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    trained_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_dataset_record_dataset_id ON dataset_record(dataset_id);
CREATE INDEX IF NOT EXISTS idx_dataset_record_assignee ON dataset_record(assignee);
CREATE INDEX IF NOT EXISTS idx_model_version_algorithm ON model_version(algorithm_type);
