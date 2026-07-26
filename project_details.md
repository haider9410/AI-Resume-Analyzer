# 🚀 AI Resume Analyser - Project Overview

This document provides a comprehensive technical breakdown of your AI Resume Analyser project. You can use this information directly for your college presentation, project report, or GitHub README.

## 💻 Tech Stack Summary

This project is a **Full-Stack Web Application** that utilizes modern technologies and AI to parse, evaluate, and score user resumes against specific job roles.

### 🎨 Frontend (Client-Side)
The frontend is built for high performance and a dynamic user experience.
* **Core Framework:** React 19
* **Language:** JavaScript (ES6+) / JSX
* **Build Tool:** Vite (For lightning-fast development and optimized production builds)
* **Styling:** CSS3 (Vanilla CSS)
* **Routing:** React Router DOM (Enables seamless Single-Page Application navigation)
* **Key Libraries:** 
  * `react-toastify` (For elegant push notifications and alerts)
  * `react-circular-progress-bar` (For visually displaying the ATS and relevance scores)

### ⚙️ Backend (Server-Side)
The backend provides a robust, secure, and scalable RESTful API architecture.
* **Core Framework:** Spring Boot 3.5.x
* **Language:** Java 25
* **Security:** Spring Security (Implementing stateless authentication)
* **Authentication:** JWT (JSON Web Tokens) for secure, stateless user sessions
* **Database Management:** Spring Data JPA / Hibernate (ORM)
* **Connection Pooling:** HikariCP
* **Document Parsing:** Apache Tika (Used to extract raw text from uploaded PDF/Word resumes)
* **Email Service:** Brevo (Sendinblue) Transactional Email API for OTP verification

### 🧠 Artificial Intelligence Integration
* **AI Provider:** Groq API
* **Model Used:** `llama-3.3-70b-versatile` (Meta's open-source 70-billion parameter model)
* **Functionality:** The backend extracts text from the resume and sends it to the Groq API along with a highly-tuned prompt. The AI acts as an ATS (Applicant Tracking System) to score the resume, generate pros/cons, and dynamically suggest real-world job roles.

### 🗄️ Database
* **Database Engine:** MySQL
* **Structure:** Relational Database

---

## 🏗️ Architecture Flow
1. **User Authentication:** Users sign up or log in. The backend validates credentials and issues a secure JWT token.
2. **Resume Upload:** The user uploads a resume file and enters a target job role.
3. **Parsing:** The Spring Boot backend receives the multipart file and uses **Apache Tika** to convert the document into raw text.
4. **AI Evaluation:** The backend packages the text and target role, sending an HTTP request to the **Groq API**.
5. **Dynamic Job Suggestions:** The backend makes a secondary request to the Groq API to generate 3 realistic, highly relevant job postings based on the user's role.
6. **Data Persistence:** The parsed results and scores are securely stored in the **MySQL database** using Spring Data JPA.
7. **Frontend Rendering:** The React frontend receives the JSON response and dynamically renders the scores, pros, cons, suggestions, and job recommendations using interactive components.
