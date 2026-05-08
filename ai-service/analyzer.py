import traceback

WEAKNESS_PATTERNS = {
    "DSA": ["algorithm", "data structure", "leetcode", "coding", "dsa", "complexity", "time limit", "memory limit"],
    "System Design": ["system design", "architecture", "scalability", "design", "distribute", "throughput", "latency"],
    "Communication": ["communication", "clarity", "articulate", "verbal", "unclear", "rambling", "concise"],
    "Domain Knowledge": ["domain", "knowledge", "expertise", "technical depth", "framework", "library", "tools"],
    "Cultural Fit": ["culture", "team", "collaboration", "fit", "values", "behavior"],
    "Behavioral": ["behavioral", "situation", "star method", "examples", "past experience", "leadership"]
}

def extract_insights(text: str, polarity: float):
    text_lower = text.lower()
    weaknesses = []
    strengths = []
    improvement_areas = []
    keywords = []

    for category, patterns in WEAKNESS_PATTERNS.items():
        matched = False
        for pattern in patterns:
            if pattern in text_lower:
                matched = True
                if pattern not in keywords:
                    keywords.append(pattern)

        if matched:
            if polarity < -0.1:
                weaknesses.append(category)
                priority = "HIGH" if polarity < -0.4 else "MEDIUM"
                improvement_areas.append({
                    "area": category,
                    "detail": f"Needs improvement in {category} based on feedback.",
                    "priority": priority
                })
            elif polarity > 0.1:
                strengths.append(category)
            else:
                # Neutral, still mention it as an area to watch
                improvement_areas.append({
                    "area": category,
                    "detail": f"Continue practicing and refining {category}.",
                    "priority": "LOW"
                })

    return {
        "extracted_weaknesses": weaknesses,
        "extracted_strengths": strengths,
        "improvement_areas": improvement_areas,
        "keywords": keywords,
        "sentiment_label": "POSITIVE" if polarity > 0.1 else ("NEGATIVE" if polarity < -0.1 else "NEUTRAL")
    }
