import os
import json
import time
import re
import pandas as pd
import numpy as np
import joblib
from sklearn.model_selection import train_test_split
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression

from evaluation import evaluate_model_performance, benchmark_inference_latency

MODEL_DIR = os.path.join(os.path.dirname(__file__), "models")
DATA_PATH = os.path.join(os.path.dirname(__file__), "data", "training_data.csv")

VALID_ISSUE_TYPES = ["BUG", "FEATURE", "DOCUMENTATION", "QUESTION", "PERFORMANCE", "SECURITY"]
VALID_PRIORITIES = ["LOW", "MEDIUM", "HIGH", "CRITICAL"]

LABEL_TYPE_MAPPING = {
    "bug": "BUG", "defect": "BUG", "crash": "BUG", "error": "BUG",
    "feature": "FEATURE", "enhancement": "FEATURE", "proposal": "FEATURE",
    "documentation": "DOCUMENTATION", "docs": "DOCUMENTATION", "doc": "DOCUMENTATION",
    "question": "QUESTION", "help": "QUESTION", "support": "QUESTION",
    "performance": "PERFORMANCE", "perf": "PERFORMANCE", "latency": "PERFORMANCE", "memory": "PERFORMANCE",
    "security": "SECURITY", "vulnerability": "SECURITY", "cve": "SECURITY", "auth": "SECURITY"
}

LABEL_PRIORITY_MAPPING = {
    "critical": "CRITICAL", "p0": "CRITICAL", "blocker": "CRITICAL", "urgent": "CRITICAL",
    "high": "HIGH", "p1": "HIGH", "major": "HIGH",
    "medium": "MEDIUM", "p2": "MEDIUM", "normal": "MEDIUM",
    "low": "LOW", "p3": "LOW", "minor": "LOW", "trivial": "LOW"
}

def clean_text(text):
    if not text or pd.isna(text):
        return ""
    text = str(text)
    # Normalize whitespace while preserving technical terms
    text = re.sub(r'\s+', ' ', text).strip()
    return text.lower()

def normalize_issue_type(raw_type, labels_str):
    if pd.notna(raw_type) and str(raw_type).strip().upper() in VALID_ISSUE_TYPES:
        return str(raw_type).strip().upper()
    if pd.notna(labels_str):
        for token in str(labels_str).lower().replace(',', ' ').split():
            if token in LABEL_TYPE_MAPPING:
                return LABEL_TYPE_MAPPING[token]
    return "BUG"

def normalize_priority(raw_priority, labels_str):
    if pd.notna(raw_priority) and str(raw_priority).strip().upper() in VALID_PRIORITIES:
        return str(raw_priority).strip().upper()
    if pd.notna(labels_str):
        for token in str(labels_str).lower().replace(',', ' ').split():
            if token in LABEL_PRIORITY_MAPPING:
                return LABEL_PRIORITY_MAPPING[token]
    return "MEDIUM"

def load_and_preprocess_data(csv_path):
    if not os.path.exists(csv_path):
        raise FileNotFoundError(f"Training dataset not found at {csv_path}")

    df = pd.read_csv(csv_path)
    print(f"Loaded {len(df)} initial records from {csv_path}")

    # Remove duplicates
    df = df.drop_duplicates(subset=["title", "body"], keep="first").copy()

    # Handle missing fields
    df["title"] = df["title"].apply(clean_text)
    df["body"] = df["body"].apply(clean_text)
    df["labels"] = df["labels"].apply(clean_text)

    # Filter records with empty title and body
    df = df[(df["title"].str.len() > 0) | (df["body"].str.len() > 0)].copy()

    # Normalize targets
    df["issue_type"] = df.apply(lambda r: normalize_issue_type(r.get("issue_type"), r.get("labels")), axis=1)
    df["priority"] = df.apply(lambda r: normalize_priority(r.get("priority"), r.get("labels")), axis=1)

    # Combine text features: title + " " + body + " " + labels
    df["combined_text"] = df["title"] + " " + df["body"] + " " + df["labels"]
    
    print(f"Cleaned dataset: {len(df)} valid records")
    print("Issue Type Distribution:\n", df["issue_type"].value_counts().to_dict())
    print("Priority Distribution:\n", df["priority"].value_counts().to_dict())

    return df

def train_pipeline(data_path=DATA_PATH):
    start_time = time.time()
    os.makedirs(MODEL_DIR, exist_ok=True)

    df = load_and_preprocess_data(data_path)

    X = df["combined_text"].values
    y_type = df["issue_type"].values
    y_prio = df["priority"].values

    # Stratified 70% Train, 15% Val, 15% Test
    X_train_val, X_test, y_type_train_val, y_type_test, y_prio_train_val, y_prio_test = train_test_split(
        X, y_type, y_prio, test_size=0.15, random_state=42, stratify=y_type
    )

    X_train, X_val, y_type_train, y_type_val, y_prio_train, y_prio_val = train_test_split(
        X_train_val, y_type_train_val, y_prio_train_val, test_size=0.176, random_state=42, stratify=y_type_train_val
    )

    print(f"Dataset split sizes: Train={len(X_train)}, Val={len(X_val)}, Test={len(X_test)}")

    # 1. Issue Type Vectorizer & Model
    type_vectorizer = TfidfVectorizer(
        ngram_range=(1, 2),
        max_features=20000,
        min_df=2,
        sublinear_tf=True
    )
    X_train_type_vec = type_vectorizer.fit_transform(X_train)
    X_test_type_vec = type_vectorizer.transform(X_test)

    type_clf = LogisticRegression(max_iter=1000, class_weight="balanced", random_state=42)
    type_clf.fit(X_train_type_vec, y_type_train)

    y_type_pred = type_clf.predict(X_test_type_vec)
    type_metrics = evaluate_model_performance(y_type_test, y_type_pred, labels=VALID_ISSUE_TYPES)

    # 2. Priority Vectorizer & Model
    prio_vectorizer = TfidfVectorizer(
        ngram_range=(1, 2),
        max_features=20000,
        min_df=2,
        sublinear_tf=True
    )
    X_train_prio_vec = prio_vectorizer.fit_transform(X_train)
    X_test_prio_vec = prio_vectorizer.transform(X_test)

    prio_clf = LogisticRegression(max_iter=1000, class_weight="balanced", random_state=42)
    prio_clf.fit(X_train_prio_vec, y_prio_train)

    y_prio_pred = prio_clf.predict(X_test_prio_vec)
    prio_metrics = evaluate_model_performance(y_prio_test, y_prio_pred, labels=VALID_PRIORITIES)

    # Save artifact models
    joblib.dump(type_vectorizer, os.path.join(MODEL_DIR, "issue_type_vectorizer.pkl"))
    joblib.dump(type_clf, os.path.join(MODEL_DIR, "issue_type_model.pkl"))
    joblib.dump(prio_vectorizer, os.path.join(MODEL_DIR, "priority_vectorizer.pkl"))
    joblib.dump(prio_clf, os.path.join(MODEL_DIR, "priority_model.pkl"))

    # Benchmark latency
    def predict_sample(sample_text):
        vec_t = type_vectorizer.transform([sample_text])
        _ = type_clf.predict(vec_t)
        vec_p = prio_vectorizer.transform([sample_text])
        _ = prio_clf.predict(vec_p)

    sample_inputs = X_test[:10] if len(X_test) >= 10 else X_train[:10]
    avg_latency_ms = benchmark_inference_latency(predict_sample, sample_inputs, runs=50)

    training_time_sec = round(time.time() - start_time, 2)

    # Compute total model files size in MB
    total_model_bytes = sum(
        os.path.getsize(os.path.join(MODEL_DIR, f))
        for f in os.listdir(MODEL_DIR) if f.endswith('.pkl')
    )
    model_size_mb = round(total_model_bytes / (1024 * 1024), 2)

    evaluation_report = {
        "datasetVersion": "1.0.0",
        "trainedAt": time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime()),
        "trainingRecords": len(X_train),
        "testingRecords": len(X_test),
        "trainingTimeSec": training_time_sec,
        "inferenceLatencyMs": avg_latency_ms,
        "modelSizeMb": model_size_mb,
        "issueType": type_metrics,
        "priority": prio_metrics
    }

    metrics_path = os.path.join(MODEL_DIR, "evaluation_metrics.json")
    with open(metrics_path, "w") as f:
        json.dump(evaluation_report, f, indent=2)

    print("\n--- Model Training Pipeline Completed ---")
    print(f"Training Time: {training_time_sec}s | Inference Latency: {avg_latency_ms} ms")
    print(f"Issue Type Accuracy: {type_metrics['accuracy']} | Macro F1: {type_metrics['macroF1']}")
    print(f"Priority Accuracy: {prio_metrics['accuracy']} | Macro F1: {prio_metrics['macroF1']}")
    print(f"Saved models and metrics report to {metrics_path}\n")

    return evaluation_report

if __name__ == "__main__":
    train_pipeline()
