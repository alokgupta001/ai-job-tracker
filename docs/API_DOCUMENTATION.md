# AI-Powered Job Application Tracker API Documentation

## Base URL
```
http://localhost:8080/api
```

All endpoints except `/api/auth/*` require a JWT token in the `Authorization` header:
```
Authorization: Bearer <token>
```

---

## Authentication

### Register
```http
POST /api/auth/register
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123"
}
```
**Response 200:**
```json
{ "token": "eyJ...", "name": "John Doe", "email": "john@example.com" }
```

### Login
```http
POST /api/auth/login
Content-Type: application/json

{ "email": "john@example.com", "password": "password123" }
```
**Response 200:**
```json
{ "token": "eyJ...", "name": "John Doe", "email": "john@example.com" }
```

---

## Applications

### List Applications
```http
GET /api/applications?status=Applied&search=Google
```

### Create Application
```http
POST /api/applications
Content-Type: application/json

{
  "companyName": "Google",
  "jobRole": "Software Engineer",
  "location": "Mountain View, CA",
  "platform": "LinkedIn",
  "applicationDate": "2026-03-10",
  "status": "Applied",
  "followUpDate": "2026-03-20",
  "notes": "Applied through referral"
}
```

### Update Application
```http
PUT /api/applications/{id}
```
Same body as create.

### Delete Application
```http
DELETE /api/applications/{id}
```

### Add Feedback (with AI Sentiment Analysis)
```http
POST /api/applications/{id}/feedback
Content-Type: application/json

{ "recruiterFeedback": "We were impressed with your profile..." }
```
**Response 200:**
```json
{
  "application": { ... },
  "sentimentAnalysis": {
    "sentiment": "Positive",
    "polarity": 0.5,
    "subjectivity": 0.6,
    "improvement": "Your profile made a strong impression..."
  }
}
```

---

## Resumes

### Upload Resume
```http
POST /api/resumes/upload
Content-Type: multipart/form-data

file: <binary>
resumeName: "Software Engineer Resume"
```

### List Resumes
```http
GET /api/resumes
```

### Download Resume
```http
GET /api/resumes/download/{id}
```

### Delete Resume
```http
DELETE /api/resumes/{id}
```

---

## Dashboard

### Get Stats
```http
GET /api/dashboard/stats
```
**Response:**
```json
{ "totalApplications": 10, "interviews": 3, "rejections": 2, "offers": 1, "applied": 4 }
```

### Status Distribution
```http
GET /api/dashboard/status-distribution
```

### Weekly Activity
```http
GET /api/dashboard/weekly-activity
```

### Weekly Reports
```http
GET /api/dashboard/weekly-report
```

---

## AI Sentiment Service (Direct)

### Analyze Feedback
```http
POST http://localhost:8000/analyze-feedback
Content-Type: application/json

{ "feedback": "We loved your profile but went with another candidate." }
```
**Response:**
```json
{
  "sentiment": "Neutral",
  "polarity": 0.1,
  "subjectivity": 0.5,
  "improvement": "Improve interview communication..."
}
```
