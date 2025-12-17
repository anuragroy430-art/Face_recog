# Face Recognition Attendance Management System

This project consists of a Python FastAPI backend and a Java Swing frontend.

## Project Structure

- **backend/**: Contains the Python FastAPI server, face recognition logic, and SQLite database.
- **frontend/**: Contains the Java Swing desktop application for registering students and marking attendance.
- **schema.sql**: SQL reference for the database schema.

## Quick Start

### 1. Start the Backend
Navigate to the `backend` directory and follow the instructions in `backend/README.md`.
Basically:
```bash
cd backend
pip install -r requirements.txt
uvicorn app.main:app --reload
```

### 2. Run the Frontend
Navigate to the `frontend` directory and follow the instructions in `frontend/README.md`.
Basically:
```bash
cd frontend
mvn clean package
java -jar target/face-recognition-client-1.0-SNAPSHOT.jar
```

## Features
- **Register**: Capture face and details to save to the database.
- **Mark Attendance**: Real-time face recognition to mark attendance.
- **View**: Check attendance history and daily logs.
