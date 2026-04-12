# 🚀 AI-Powered Job Application Tracker

A full-stack platform for job seekers to track applications, manage resumes, automate reminders, and analyze recruiter feedback using **AI sentiment analysis**.

## Architecture

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│   React +    │────▶│  Spring Boot │────▶│  Python      │     │   MySQL      │
│  Tailwind    │     │  REST APIs   │     │  FastAPI     │     │   Database   │
│  (Port 3000) │     │  (Port 8080) │     │  (Port 8000) │     │  (Port 3306) │
└──────────────┘     └──────┬───────┘     └──────────────┘     └──────────────┘
                            │                                        ▲
                            └────────────────────────────────────────┘
```

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React.js, Tailwind CSS, Recharts |
| Backend | Java 17, Spring Boot 3.2, JPA |
| Auth | JWT + BCrypt |
| AI Service | Python 3.11, FastAPI, TextBlob |
| Database | MySQL 8.0 |
| Email | Spring Mail (SMTP) |
| Deployment | Docker + Docker Compose |

## Features

- **User Authentication** — Register, Login, Logout with JWT
- **Application CRUD** — Add, edit, delete, filter by status, search by company
- **Resume Manager** — Upload, download, versioning
- **Dashboard Analytics** — Stat cards, pie chart, area chart, bar chart
- **AI Sentiment Analysis** — Analyze recruiter feedback using NLP
- **Email Reminders** — Automated follow-up and interview reminders
- **Weekly Reports** — Auto-generated progress metrics
- **Dark Mode** — Full dark/light theme toggle
- **Mobile Responsive** — Works on all screen sizes

---

## Quick Start (For New Developers)

### 1. Fork and Clone
Fork this repository to your GitHub account, then clone it to your machine:
```bash
git clone https://github.com/YourUsername/ai-job-tracker.git
cd ai-job-tracker
```

### 2. Set up Environment Variables
Duplicate the example file and fill in your secure credentials (like database passwords and API keys). *Note: Your `.env` will remain secure locally because of the `.gitignore`.*
```bash
cp .env.example .env
```
Open `.env` and fill in your details.

### 3. Run with Docker (Recommended & Easiest)
You do not need to install Java, Python, or MySQL locally. Docker handles everything, including automatically building the database and injecting placeholder data via `schema.sql` and `seed.sql`.
```bash
docker-compose up --build -d
```

### 4. Access the App
- **Frontend / Dashboard:** http://localhost  *(or http://localhost:80)*
- **Backend API:**  http://localhost:8080
- **AI Service:**   http://localhost:8000

### Run Locally (Development)

#### 1. Database
```bash
# Start MySQL and create the database
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

#### 2. AI Service
```bash
cd ai-service
pip install -r requirements.txt
python -m textblob.download_corpora
uvicorn main:app --reload --port 8000
```

#### 3. Backend
```bash
cd backend
./mvnw spring-boot:run
# Or: mvn spring-boot:run
```

#### 4. Frontend
```bash
cd frontend
npm install
npm start
# Opens at http://localhost:3000
```

### Demo Account
After running seed data:
- **Email:** john@example.com
- **Password:** password123

---

## Project Structure

```
├── frontend/              # React + Tailwind CSS
│   ├── src/
│   │   ├── components/    # Layout, StatCard, StatusBadge
│   │   ├── context/       # AuthContext, ThemeContext
│   │   ├── pages/         # All page components
│   │   └── services/      # API client (Axios)
│   └── Dockerfile
├── backend/               # Spring Boot
│   └── src/main/java/com/jobtracker/
│       ├── controller/    # REST controllers
│       ├── service/       # Business logic
│       ├── repository/    # JPA repositories
│       ├── model/         # JPA entities
│       ├── dto/           # Request/Response DTOs
│       ├── security/      # JWT + Spring Security
│       └── scheduler/     # Email reminder cron jobs
├── ai-service/            # Python FastAPI
│   ├── main.py            # FastAPI app
│   └── sentiment_model.py # TextBlob analysis
├── database/              # MySQL
│   ├── schema.sql         # Table definitions
│   └── seed.sql           # Sample data
├── docs/                  # Documentation
│   └── API_DOCUMENTATION.md
├── docker-compose.yml
└── .env.example
```

## API Endpoints

See [API Documentation](docs/API_DOCUMENTATION.md) for details.

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register |
| POST | `/api/auth/login` | Login |
| GET | `/api/applications` | List apps |
| POST | `/api/applications` | Create app |
| PUT | `/api/applications/{id}` | Update app |
| DELETE | `/api/applications/{id}` | Delete app |
| POST | `/api/applications/{id}/feedback` | Analyze feedback |
| POST | `/api/resumes/upload` | Upload resume |
| GET | `/api/resumes` | List resumes |
| GET | `/api/dashboard/stats` | Get stats |
| GET | `/api/dashboard/weekly-report` | Weekly report |

## Deployment

### AWS / Cloud
1. Push images to ECR/Docker Hub
2. Use ECS, EKS, or EC2 with Docker Compose
3. Use RDS for MySQL
4. Set environment variables from `.env.example`

### Firebase
- Deploy frontend to Firebase Hosting
- Use Cloud Run for backend and AI service

### Render
- Deploy each service as a separate Web Service
- Use Render's managed MySQL or external DB

## License
MIT
