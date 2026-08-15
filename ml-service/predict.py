import os
import re
import joblib
import numpy as np

MODEL_DIR = os.path.join(os.path.dirname(__file__), "models")

AUTO_TRIAGE_THRESHOLD = float(os.getenv("AUTO_TRIAGE_THRESHOLD", "0.85"))
REVIEW_THRESHOLD = float(os.getenv("REVIEW_THRESHOLD", "0.60"))

class Predictor:
    def __init__(self, model_dir=MODEL_DIR):
        self.model_dir = model_dir
        self.issue_type_vectorizer = None
        self.issue_type_model = None
        self.priority_vectorizer = None
        self.priority_model = None
        self.is_loaded = False
        self.load_models()

    def load_models(self):
        try:
            type_vec_path = os.path.join(self.model_dir, "issue_type_vectorizer.pkl")
            type_model_path = os.path.join(self.model_dir, "issue_type_model.pkl")
            prio_vec_path = os.path.join(self.model_dir, "priority_vectorizer.pkl")
            prio_model_path = os.path.join(self.model_dir, "priority_model.pkl")

            if (os.path.exists(type_vec_path) and os.path.exists(type_model_path) and
                os.path.exists(prio_vec_path) and os.path.exists(prio_model_path)):
                
                self.issue_type_vectorizer = joblib.load(type_vec_path)
                self.issue_type_model = joblib.load(type_model_path)
                self.priority_vectorizer = joblib.load(prio_vec_path)
                self.priority_model = joblib.load(prio_model_path)
                self.is_loaded = True
                print("ML Service models loaded successfully into memory.")
            else:
                print("Warning: ML model pkl files not found. Run train.py first.")
                self.is_loaded = False
        except Exception as e:
            print(f"Error loading ML models: {e}")
            self.is_loaded = False

    def clean_text(self, text):
        if not text:
            return ""
        text = str(text)
        text = re.sub(r'\s+', ' ', text).strip()
        return text.lower()

    def predict(self, title, body="", labels=None):
        if not self.is_loaded:
            self.load_models()

        if not self.is_loaded:
            # Safe fallback if models haven't been trained yet
            return {
                "issueType": "BUG",
                "issueTypeConfidence": 0.50,
                "priority": "MEDIUM",
                "priorityConfidence": 0.50,
                "overallConfidence": 0.50,
                "triageStatus": "LOW_CONFIDENCE",
                "warning": "ML models not trained yet. Default fallback predictions returned."
            }

        labels_str = " ".join(labels) if isinstance(labels, list) else str(labels or "")
        combined_text = f"{self.clean_text(title)} {self.clean_text(body)} {self.clean_text(labels_str)}"

        # 1. Issue Type Prediction
        type_vec = self.issue_type_vectorizer.transform([combined_text])
        type_pred = self.issue_type_model.predict(type_vec)[0]
        type_probas = self.issue_type_model.predict_proba(type_vec)[0]
        type_conf = float(np.max(type_probas))

        # 2. Priority Prediction
        prio_vec = self.priority_vectorizer.transform([combined_text])
        prio_pred = self.priority_model.predict(prio_vec)[0]
        prio_probas = self.priority_model.predict_proba(prio_vec)[0]
        prio_conf = float(np.max(prio_probas))

        # 3. Overall Confidence & Triage Status
        overall_conf = float(round((type_conf + prio_conf) / 2.0, 4))

        if overall_conf >= AUTO_TRIAGE_THRESHOLD:
            triage_status = "AUTO_TRIAGED"
        elif overall_conf >= REVIEW_THRESHOLD:
            triage_status = "REVIEW_RECOMMENDED"
        else:
            triage_status = "LOW_CONFIDENCE"

        return {
            "issueType": str(type_pred),
            "issueTypeConfidence": float(round(type_conf, 4)),
            "priority": str(prio_pred),
            "priorityConfidence": float(round(prio_conf, 4)),
            "overallConfidence": overall_conf,
            "triageStatus": triage_status
        }
