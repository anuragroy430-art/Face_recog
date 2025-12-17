# Face Recognition Attendance System - Frontend (Java Swing)

## Prerequisites
1. Java JDK 11 or higher
2. Maven

## Setup & Run
1. Navigate to the `frontend` folder.
2. Build the project:
   ```bash
   mvn clean package
   ```
3. Run the application:
   ```bash
   java -jar target/face-recognition-client-1.0-SNAPSHOT.jar
   ```

## Features
- **Mark Attendance**: Uses webcam to capture face and send to backend.
- **Register Student**: Capture face and register new student details.
- **View Records**: See today's attendance and search history.

## Troubleshooting
- If the camera doesn't open, ensure no other app is using it.
- Ensure the Backend server is running on `http://localhost:8000`.
