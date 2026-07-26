# 🚀 AI Resume Analyser & ATS Score Generator

A full-stack, enterprise-ready AI Web Application built with **React**, **Spring Boot**, **MySQL**, and **Groq AI API** (`llama-3.3-70b-versatile`). It parses resumes, calculates Applicant Tracking System (ATS) scores, generates detailed strengths & improvement feedback, and recommends live job roles.

---

## 🌟 Key Features

- 📄 **Multi-Format Resume Parsing**: Supports PDF and Word documents via **Apache Tika**.
- 🧠 **AI-Powered ATS Scoring**: Evaluates resumes against specific job titles using Meta's `llama-3.3-70b-versatile` model via **Groq API**.
- 🔐 **Secure Authentication**: Stateless JWT session management, BCrypt password hashing, and Google OAuth2 Sign-In support.
- ✉️ **OTP Verification**: Email OTP verification for sign-up and password resets via SMTP / Brevo.
- 💼 **Job Role Recommendations**: Dynamic job matching powered by AI and Adzuna API integration.
- 🎨 **Modern Responsive UI**: Dynamic React Single Page Application (SPA) with real-time feedback notifications.
- 🐳 **Docker & Render Ready**: Automated Docker multi-stage build setup ready for cloud deployment.

---

## 💻 Tech Stack

### Frontend
- **Framework**: React 19 + Vite
- **Styling**: Modern CSS3 (Glassmorphism & animations)
- **Routing**: React Router DOM v7
- **Icons & UI**: Lucide React, React Toastify, React Circular Progressbar

### Backend
- **Framework**: Spring Boot 3.5.x (Java 21+)
- **Security**: Spring Security + JWT (JSON Web Tokens)
- **Database**: MySQL + Hibernate / Spring Data JPA
- **Document Extraction**: Apache Tika 3.1.0
- **Email Service**: Spring Boot Starter Mail / SMTP

### AI Integration
- **Provider**: Groq API
- **Model**: `llama-3.3-70b-versatile`

---

## 🛠️ Environment Configuration

Before running the application, copy `.env.example` to `.env` or set the following environment variables on your system/hosting provider:

```bash
# Database
DB_URL=jdbc:mysql://localhost:3306/resume_db
DB_USERNAME=root
DB_PASSWORD=your_mysql_password

# Email / OTP Service
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_email_app_password

# Groq AI API Key (Get at https://console.groq.com/)
GROQ_API_KEY=gsk_your_groq_api_key

# Google OAuth2 Credentials (Optional)
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret

# Adzuna Job API Credentials (Optional)
ADZUNA_APP_ID=your_adzuna_app_id
ADZUNA_API_KEY=your_adzuna_api_key

# JWT Signing Secret (Minimum 32 characters)
JWT_SECRET=your_super_secret_jwt_key_at_least_32_bytes
```

---

## 🚀 How to Run Locally

### Prerequisites
- **Java JDK 21** or higher
- **Node.js 18+** & **npm**
- **MySQL Database Server**

### 1. Database Setup
Create a MySQL database named `resume_db`:
```sql
CREATE DATABASE resume_db;
```

### 2. Backend Setup
Navigate to the backend project directory and run with Maven:

```bash
cd Resume-Analyser-main
./mvnw spring-boot:run
```
*The backend server starts at `http://localhost:8080`.*

### 3. Frontend Setup (Optional - for development)
If you want to run the React frontend in hot-reload development mode:

```bash
cd Resume-Analyser-main/frontend
npm install
npm run dev
```

---

## 🐳 Running with Docker

Build and run the Docker image locally:

```bash
cd Resume-Analyser-main
docker build -t resume-analyser .
docker run -p 8080:8080 --env-file ../.env resume-analyser
```

---

## 🔒 Security & Privacy Notice

This repository contains **no hardcoded secrets or API keys**. All credentials are retrieved at runtime through environment variables or fallbacks defined in `application.properties`.

---

## 📄 License

This project is open-source and available under the [MIT License](LICENSE).
