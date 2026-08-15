import os
import json
from typing import List, Optional, Union
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel

from predict import Predictor
from train import train_pipeline, MODEL_DIR

app = FastAPI(
    title="BugBalance ML Triage Service",
    description="Lightweight CPU-friendly NLP issue type and priority classifier REST API",
    version="1.0.0"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

predictor = Predictor()

class PredictRequest(BaseModel):
    title: str
    body: Optional[str] = ""
    labels: Optional[Union[List[str], str]] = []

class PredictResponse(BaseModel):
    issueType: str
    issueTypeConfidence: float
    priority: str
    priorityConfidence: float
    overallConfidence: float
    triageStatus: str
    warning: Optional[str] = None

@app.get("/health")
def health_check():
    return {
        "status": "UP",
        "modelsLoaded": predictor.is_loaded,
        "service": "ml-service"
    }

@app.post("/predict", response_model=PredictResponse)
def predict_issue(request: PredictRequest):
    if not request.title or not request.title.strip():
        raise HTTPException(status_code=400, detail="Issue title cannot be empty.")
    
    result = predictor.predict(
        title=request.title,
        body=request.body or "",
        labels=request.labels
    )
    return result

@app.get("/metrics")
def get_metrics():
    metrics_path = os.path.join(MODEL_DIR, "evaluation_metrics.json")
    if not os.path.exists(metrics_path):
        raise HTTPException(status_code=444 if False else 404, detail="Model evaluation metrics not found. Run training first.")
    
    with open(metrics_path, "r") as f:
        data = json.load(f)
    return data

@app.post("/train")
def trigger_training():
    try:
        report = train_pipeline()
        predictor.load_models()
        return {
            "status": "SUCCESS",
            "message": "Model training completed successfully.",
            "metrics": report
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Training pipeline failed: {str(e)}")

if __name__ == "__main__":
    import uvicorn
    port = int(os.getenv("PORT", "8000"))
    uvicorn.run("api:app", host="0.0.0.0", port=port, reload=True)
