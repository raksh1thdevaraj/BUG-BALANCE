-- Flyway Migration V4: ML Issue Classification, Priority & Triage Confidence Schema Extensions

ALTER TABLE issue ADD COLUMN IF NOT EXISTS issue_type VARCHAR(50) DEFAULT 'BUG';
ALTER TABLE issue ADD COLUMN IF NOT EXISTS issue_type_confidence DOUBLE PRECISION DEFAULT 0.0;
ALTER TABLE issue ADD COLUMN IF NOT EXISTS priority_confidence DOUBLE PRECISION DEFAULT 0.0;
ALTER TABLE issue ADD COLUMN IF NOT EXISTS overall_confidence DOUBLE PRECISION DEFAULT 0.0;
ALTER TABLE issue ADD COLUMN IF NOT EXISTS triage_status VARCHAR(50) DEFAULT 'AUTO_TRIAGED';

ALTER TABLE triage_prediction_record ADD COLUMN IF NOT EXISTS predicted_issue_type VARCHAR(50);
ALTER TABLE triage_prediction_record ADD COLUMN IF NOT EXISTS predicted_priority VARCHAR(50);
ALTER TABLE triage_prediction_record ADD COLUMN IF NOT EXISTS issue_type_confidence DOUBLE PRECISION DEFAULT 0.0;
ALTER TABLE triage_prediction_record ADD COLUMN IF NOT EXISTS priority_confidence DOUBLE PRECISION DEFAULT 0.0;
ALTER TABLE triage_prediction_record ADD COLUMN IF NOT EXISTS overall_confidence DOUBLE PRECISION DEFAULT 0.0;
ALTER TABLE triage_prediction_record ADD COLUMN IF NOT EXISTS triage_status VARCHAR(50);
ALTER TABLE triage_prediction_record ADD COLUMN IF NOT EXISTS developer_match_score DOUBLE PRECISION DEFAULT 0.0;
ALTER TABLE triage_prediction_record ADD COLUMN IF NOT EXISTS developer_ranking_json TEXT;
