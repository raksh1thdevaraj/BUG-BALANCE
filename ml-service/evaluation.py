import time
import numpy as np
from sklearn.metrics import accuracy_score, precision_recall_fscore_support, confusion_matrix

def evaluate_model_performance(y_true, y_pred, labels=None):
    """
    Computes comprehensive, un-fabricated classification metrics:
    - Accuracy
    - Precision (macro & weighted)
    - Recall (macro & weighted)
    - Macro F1-score
    - Weighted F1-score
    - Confusion Matrix
    """
    accuracy = float(accuracy_score(y_true, y_pred))
    
    macro_prec, macro_rec, macro_f1, _ = precision_recall_fscore_support(
        y_true, y_pred, average='macro', zero_division=0
    )
    weighted_prec, weighted_rec, weighted_f1, _ = precision_recall_fscore_support(
        y_true, y_pred, average='weighted', zero_division=0
    )
    
    unique_labels = labels if labels is not None else sorted(list(set(y_true) | set(y_pred)))
    cm = confusion_matrix(y_true, y_pred, labels=unique_labels).tolist()
    
    return {
        "accuracy": round(accuracy, 4),
        "precision": round(float(macro_prec), 4),
        "recall": round(float(macro_rec), 4),
        "macroF1": round(float(macro_f1), 4),
        "weightedF1": round(float(weighted_f1), 4),
        "weightedPrecision": round(float(weighted_prec), 4),
        "weightedRecall": round(float(weighted_rec), 4),
        "classes": unique_labels,
        "confusionMatrix": cm
    }

def benchmark_inference_latency(predict_fn, sample_inputs, runs=100):
    """
    Measures actual average inference latency in milliseconds over sample inputs.
    """
    if not sample_inputs:
        return 0.0
    
    start_time = time.perf_counter()
    for _ in range(runs):
        for sample in sample_inputs:
            predict_fn(sample)
    total_time = time.perf_counter() - start_time
    avg_latency_ms = (total_time / (runs * len(sample_inputs))) * 1000.0
    return round(avg_latency_ms, 2)
