-- V1__init_schema.sql
-- Initial database schema for BugBalance

-- 1. App User Table
CREATE TABLE app_user (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_app_user_email ON app_user(email);

-- 2. Developer Table
CREATE TABLE developer (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT UNIQUE REFERENCES app_user(id) ON DELETE SET NULL,
    display_name VARCHAR(255) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    joined_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    self_declared_skills TEXT
);

CREATE INDEX idx_developer_is_active ON developer(is_active);

-- 3. Component Table
CREATE TABLE component (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT
);

-- 4. Issue Table
CREATE TABLE issue (
    id BIGSERIAL PRIMARY KEY,
    external_id VARCHAR(100),
    source VARCHAR(50) DEFAULT 'GITHUB',
    title VARCHAR(500) NOT NULL,
    description TEXT,
    component_id BIGINT REFERENCES component(id) ON DELETE SET NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'OPEN',
    priority VARCHAR(50) DEFAULT 'MEDIUM',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    closed_at TIMESTAMP WITH TIME ZONE,
    actual_fixer_id BIGINT REFERENCES developer(id) ON DELETE SET NULL
);

CREATE INDEX idx_issue_status ON issue(status);
CREATE INDEX idx_issue_component_id ON issue(component_id);
CREATE INDEX idx_issue_created_at ON issue(created_at);
CREATE INDEX idx_issue_external_id ON issue(external_id);

-- 5. Issue Feature Vector Table
CREATE TABLE issue_feature_vector (
    id BIGSERIAL PRIMARY KEY,
    issue_id BIGINT NOT NULL UNIQUE REFERENCES issue(id) ON DELETE CASCADE,
    vector_json TEXT NOT NULL,
    computed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 6. Developer Expertise Table
CREATE TABLE developer_expertise (
    id BIGSERIAL PRIMARY KEY,
    developer_id BIGINT NOT NULL REFERENCES developer(id) ON DELETE CASCADE,
    component_id BIGINT NOT NULL REFERENCES component(id) ON DELETE CASCADE,
    fix_count INT NOT NULL DEFAULT 0,
    last_fix_at TIMESTAMP WITH TIME ZONE,
    recency_weighted_score DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    CONSTRAINT uq_dev_component UNIQUE (developer_id, component_id)
);

CREATE INDEX idx_dev_expertise_composite ON developer_expertise(developer_id, component_id);

-- 7. Workload Snapshot Table
CREATE TABLE workload_snapshot (
    id BIGSERIAL PRIMARY KEY,
    developer_id BIGINT NOT NULL REFERENCES developer(id) ON DELETE CASCADE,
    open_issue_count INT NOT NULL DEFAULT 0,
    captured_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_workload_dev_time ON workload_snapshot(developer_id, captured_at);

-- 8. Assignment Recommendation Table
CREATE TABLE assignment_recommendation (
    id BIGSERIAL PRIMARY KEY,
    issue_id BIGINT NOT NULL REFERENCES issue(id) ON DELETE CASCADE,
    developer_id BIGINT NOT NULL REFERENCES developer(id) ON DELETE CASCADE,
    rank INT NOT NULL,
    expertise_score DOUBLE PRECISION NOT NULL,
    workload_score DOUBLE PRECISION NOT NULL,
    final_score DOUBLE PRECISION NOT NULL,
    strategy VARCHAR(50) NOT NULL,
    generated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_recommendation_issue_strategy ON assignment_recommendation(issue_id, strategy);

-- 9. Assignment Table (Human Decisions)
CREATE TABLE assignment (
    id BIGSERIAL PRIMARY KEY,
    issue_id BIGINT NOT NULL UNIQUE REFERENCES issue(id) ON DELETE CASCADE,
    developer_id BIGINT NOT NULL REFERENCES developer(id) ON DELETE CASCADE,
    matched_top_suggestion BOOLEAN NOT NULL DEFAULT FALSE,
    decided_by BIGINT REFERENCES app_user(id) ON DELETE SET NULL,
    decided_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 10. Evaluation Run Table
CREATE TABLE evaluation_run (
    id BIGSERIAL PRIMARY KEY,
    strategy VARCHAR(50) NOT NULL,
    lambda_value DOUBLE PRECISION,
    dataset_split_date TIMESTAMP WITH TIME ZONE,
    run_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notes TEXT
);

CREATE INDEX idx_evaluation_run_at ON evaluation_run(run_at);

-- 11. Evaluation Result Table
CREATE TABLE evaluation_result (
    id BIGSERIAL PRIMARY KEY,
    evaluation_run_id BIGINT NOT NULL REFERENCES evaluation_run(id) ON DELETE CASCADE,
    top1_accuracy DOUBLE PRECISION NOT NULL,
    top3_accuracy DOUBLE PRECISION NOT NULL,
    top5_accuracy DOUBLE PRECISION NOT NULL,
    workload_variance DOUBLE PRECISION NOT NULL,
    gini_coefficient DOUBLE PRECISION NOT NULL
);

CREATE INDEX idx_eval_result_run_id ON evaluation_result(evaluation_run_id);
