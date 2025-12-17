# Face Recognition Attendance System - Backend

## Setup
1. Install Python 3.8+
2. Install dependencies:
   ```bash
   pip install -r requirements.txt
   ```
   *Note: We are using OpenCV LBPH Face Recognizer instead of `face_recognition` (dlib) due to installation issues on some systems.*

## Run
```bash
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

## API Endpoints
- `POST /students/register`: Register a new student with face image.
- `POST /attendance/mark`: Mark attendance using face image.
- `GET /attendance/today`: Get today's attendance list.
- `GET /attendance/history?roll_no=X`: Get history for a student.
