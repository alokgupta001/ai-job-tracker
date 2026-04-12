"""
AI Sentiment Analysis Microservice
FastAPI service for analyzing recruiter feedback sentiment.
"""

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field
from typing import List, Dict, Any
from sentiment_model import analyze_sentiment

app = FastAPI(
    title="Job Tracker AI - Sentiment Analysis",
    description="Analyzes recruiter feedback to determine sentiment and provide improvement suggestions",
    version="1.0.0",
)

# CORS configuration
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


class FeedbackRequest(BaseModel):
    feedback: str = Field(..., min_length=3, description="Recruiter feedback text to analyze")


class SentimentResponse(BaseModel):
    polarity: float
    subjectivity: float
    sentiment_label: str
    extracted_weaknesses: List[str]
    extracted_strengths: List[str]
    improvement_areas: List[Dict[str, Any]]
    keywords: List[str]


@app.get("/")
def root():
    return {"service": "AI Sentiment Analysis", "status": "running", "version": "1.0.0"}


@app.get("/health")
def health_check():
    return {"status": "healthy"}


@app.post("/analyze-feedback", response_model=SentimentResponse)
def analyze_feedback(request: FeedbackRequest):
    """
    Analyze recruiter feedback sentiment.
    
    Returns sentiment classification (Positive/Negative/Neutral),
    polarity score, subjectivity score, and improvement suggestions.
    """
    try:
        result = analyze_sentiment(request.feedback)
        return SentimentResponse(**result)
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Analysis failed: {str(e)}")


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
