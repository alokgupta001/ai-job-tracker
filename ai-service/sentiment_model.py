"""
Sentiment Analysis Module using TextBlob
Analyzes recruiter feedback and provides actionable improvement suggestions via the analyzer module.
"""

from textblob import TextBlob
from analyzer import extract_insights


def analyze_sentiment(text: str) -> dict:
    """
    Analyze the sentiment of recruiter feedback text.
    
    Returns:
        dict with polarity, subjectivity, and extracted insights.
    """
    blob = TextBlob(text)
    polarity = round(blob.sentiment.polarity, 3)  # -1 to 1
    subjectivity = round(blob.sentiment.subjectivity, 3)
    
    # Extract insights
    insights = extract_insights(text, polarity)

    return {
        "polarity": polarity,
        "subjectivity": subjectivity,
        "sentiment_label": insights["sentiment_label"],
        "extracted_weaknesses": insights["extracted_weaknesses"],
        "extracted_strengths": insights["extracted_strengths"],
        "improvement_areas": insights["improvement_areas"],
        "keywords": insights["keywords"]
    }
