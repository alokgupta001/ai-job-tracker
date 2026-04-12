# AI Service Architecture and Structure

## Overview
The AI Microservice operates as a separate logical container within the architecture structure. It utilizes FastAPI, providing deep semantic insight analysis over arbitrary block text provided by recruiter feedback. The core goal is to extract emotional metrics, summarize weaknesses, and quantify qualitative textual feedback into quantitative structured data.

## Technologies Used
* **Python 3.x:** Highly versatile language equipped perfectly for textual processing.
* **FastAPI:** An extremely fast framework utilized to create the API wrapper in Python. Features automatic Pydantic validation of data structures.
* **TextBlob / NLTK:** Local lightweight Natural Language Processing packages resolving sentiment metrics without needing massive local LLM parameters or external paid API calls.

## Directory Structure
```text
ai-service/
├── Dockerfile           # Encapsulates dependencies and Python runtime
├── requirements.txt     # Python Pypi dependency mappings
├── main.py              # Extensively handles REST endpoints with FastAPI
├── sentiment_model.py   # Processes text, handles the NLP abstractions
└── analyzer.py          # Extracted complex logics regarding rule-sets
```

## How It's Connected
1. **Isolated Nature:** The AI-Service is not accessed directly by the frontend. It operates securely behind the backend.
2. **Backend Execution:** When a user requests "AI Feedback Tracking" on the Frontend, the Frontend talks to the **Spring Boot Backend**.
3. **Internal Container Network:** The Spring Boot backend uses `RestTemplate` to fire a local HTTP Post request across the Docker Internal network pointing to `http://ai-service:8000/analyze-feedback`.
4. **Processing & Feedback Response:** FastAPI grabs the incoming feedback, runs `sentiment_model.py`, computes the score using `TextBlob`, converts it back to standard JSON format, and returns the result to Spring Boot. Spring Boot passes it entirely back to the frontend to chart in visual layouts.

## Key Code Snippets

### 1. Main FastAPI Service Router (`ai-service/main.py`)
This file orchestrates API requests and applies Pydantic Data structure evaluations explicitly.

```python
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from typing import List, Dict, Any
from sentiment_model import analyze_sentiment

app = FastAPI(title="Job Tracker AI - Sentiment Analysis")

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

@app.post("/analyze-feedback", response_model=SentimentResponse)
def analyze_feedback(request: FeedbackRequest):
    """
    Analyze recruiter feedback sentiment.
    Returns sentiment classification and improvement suggestions.
    """
    try:
        # Offloads logic to mathematical and rule processing functions
        result = analyze_sentiment(request.feedback)
        return SentimentResponse(**result)
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Analysis failed: {str(e)}")
```

### 2. Sentiment Algorithm Definition
The actual inference logic is delegated utilizing TextBlob NLP computations.

```python
# snippet representation of sentiment_model.py / analyzer.py
from textblob import TextBlob

def analyze_sentiment(feedback: str) -> dict:
    blob = TextBlob(feedback)
    
    # Range is -1 to 1 representing negativity/positivity
    polarity = blob.sentiment.polarity
    subjectivity = blob.sentiment.subjectivity
    
    if polarity > 0.1:
        label = "Positive"
    elif polarity < -0.1:
        label = "Negative"
    else:
        label = "Neutral"
        
    # Analyze keywords, structures, and common nouns behind the feedback
    weaknesses = extract_skills_to_improve(feedback)
    strengths = extract_highlighted_skills(feedback)
    
    return {
        "polarity": float(polarity),
        "subjectivity": float(subjectivity),
        "sentiment_label": label,
        "extracted_weaknesses": weaknesses,
        "extracted_strengths": strengths,
        "improvement_areas": generate_improvement_metrics(weaknesses),
        "keywords": list(blob.noun_phrases)
    }
```
