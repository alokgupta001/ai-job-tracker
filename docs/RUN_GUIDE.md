# 🛠️ Execution Guide: How to Run the Project

This guide provides step-by-step instructions for running the AI-Powered Job Application Tracker using both **Docker** (Recommended) and **Manual** methods.

---

## 🐳 Method 1: Running with Docker (Recommended)
This is the easiest method as it automatically installs and configures all dependencies (Database, Java, Python, Nginx).

### Prerequisites
*   [Docker Desktop](https://www.docker.com/products/docker-desktop/) installed and running.

### Steps
1.  **Open Terminal** in the project root.
2.  **Start Services**:
    ```bash
    docker-compose up --build -d
    ```
3.  **Access the App**:
    *   **Frontend**: [http://localhost](http://localhost)
    *   **Backend API**: [http://localhost:8080](http://localhost:8080)
    *   **AI Service**: [http://localhost:8000](http://localhost:8000)

---

## 💻 Method 2: Running Manually (Development Mode)
Use this method if you want to modify code and see changes instantly without rebuilding containers.

### Prerequisites
*   **Java 17** (OpenJDK 17)
*   **Python 3.11+**
*   **MySQL 8.0**
*   **Maven** (If not installed, see the "Local Maven" note below)

### Step 1: Database Setup
1.  Start your local MySQL server.
2.  Create the database: `CREATE DATABASE jobtracker;`
3.  Import schema and seed data:
    ```bash
    mysql -u root -p jobtracker < database/schema.sql
    mysql -u root -p jobtracker < database/seed.sql
    ```

### Step 2: AI Sentiment Service
1.  Open a terminal in `ai-service/`.
2.  Install dependencies:
    ```bash
    pip install -r requirements.txt
    python -m textblob.download_corpora
    ```
3.  Run the service:
    ```bash
    uvicorn main:app --reload --port 8000
    ```

### Step 3: Backend (Java)
1.  Open a terminal in `backend/`.
2.  Run the application:
    ```bash
    mvn spring-boot:run
    ```
    *(Note: If Maven is not in your PATH, use the local path: `..\maven\apache-maven-3.9.6\bin\mvn.cmd spring-boot:run`)*

### Step 4: Frontend
1.  Open a terminal in `frontend/`.
2.  Start a local server:
    ```bash
    python -m http.server 5500
    ```
3.  Access the app at: **[http://localhost:5500](http://localhost:5500)**

---

## 🔑 Demo Credentials
Once the app is running (and you have imported `seed.sql`):
*   **Email**: `john@example.com`
*   **Password**: `password123`

---

## ❓ Troubleshooting & Notes

### Port Mappings
| Service | Docker Port | Manual Port |
| :--- | :--- | :--- |
| Frontend | 80 | 5500 (or any) |
| Backend | 8080 | 8080 |
| AI Service | 8000 | 8000 |
| MySQL | 3307 | 3306 |

### Environment Variables
The project uses `.env` for secrets. For manual runs, the code automatically defaults to `localhost` settings if environment variables are missing.

### Local Maven Note
If you don't have Maven installed globally, a portable version is located at:
`C:\AI Powered Job Application Tracker\maven\apache-maven-3.9.6\bin\mvn.cmd`
