from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from pydantic import BaseModel
from datetime import date, datetime
from ..database import get_db
from ..models import models
from ..services import face_service
from ..settings import load_settings, save_settings
import numpy as np

router = APIRouter()

class SettingsUpdate(BaseModel):
    start_hour: int
    end_hour: int

class AttendanceMark(BaseModel):
    face_image: str # Base64

@router.post("/mark")
def mark_attendance(data: AttendanceMark, db: Session = Depends(get_db)):
    # --- Time Fencing Logic ---
    settings = load_settings()
    START_HOUR = settings.get("start_hour", 9)
    END_HOUR = settings.get("end_hour", 18)
    
    current_hour = datetime.now().hour
    if not (START_HOUR <= current_hour < END_HOUR):
        return {
            "success": False, 
            "message": f"Attendance Closed. Allowed hours: {START_HOUR}:00 - {END_HOUR}:00", 
            "data": None
        }
    # --------------------------

    # Ensure recognizer is trained (lazy loading)
    if not face_service.is_trained:
        students = db.query(models.Student).all()
        face_service.train_recognizer(students)

    # Process input image
    unknown_face = face_service.get_face_image_from_base64(data.face_image)
    if unknown_face is None:
        return {"success": False, "message": "No face detected in input image", "data": None}
    
    # Match face
    student_id = face_service.recognize_face(unknown_face)
    
    if student_id:
        student = db.query(models.Student).filter(models.Student.id == student_id).first()
        today = date.today()
        
        # Check if already marked
        existing_attendance = db.query(models.Attendance).filter(
            models.Attendance.student_id == student_id,
            models.Attendance.date == today
        ).first()
        
        if existing_attendance:
            return {
                "success": False, 
                "message": "Attendance already marked for today", 
                "data": {
                    "name": student.name,
                    "roll_no": student.roll_no,
                    "time": str(existing_attendance.time)
                }
            }
        
        # Mark attendance
        now = datetime.now().time()
        new_attendance = models.Attendance(
            student_id=student_id,
            date=today,
            time=now,
            status="Present"
        )
        db.add(new_attendance)
        db.commit()
        
        return {
            "success": True, 
            "message": "Attendance marked successfully", 
            "data": {
                "name": student.name,
                "roll_no": student.roll_no,
                "time": str(now)
            }
        }
    else:
        return {"success": False, "message": "Face not recognized", "data": None}

@router.get("/today")
def get_today_attendance(db: Session = Depends(get_db)):
    today = date.today()
    records = db.query(models.Attendance).filter(models.Attendance.date == today).all()
    
    data = []
    for record in records:
        student = db.query(models.Student).filter(models.Student.id == record.student_id).first()
        data.append({
            "name": student.name,
            "roll_no": student.roll_no,
            "date": str(record.date),
            "time": str(record.time),
            "status": record.status
        })
        
    return {"success": True, "message": "Today's attendance", "data": data}

@router.get("/history")
def get_attendance_history(roll_no: str, db: Session = Depends(get_db)):
    student = db.query(models.Student).filter(models.Student.roll_no == roll_no).first()
    if not student:
        return {"success": False, "message": "Student not found", "data": None}
        
    records = db.query(models.Attendance).filter(models.Attendance.student_id == student.id).all()
    
    data = []
    for record in records:
        data.append({
            "date": str(record.date),
            "time": str(record.time),
            "status": record.status
        })
        
    return {"success": True, "message": f"History for {student.name}", "data": data}

@router.get("/settings")
def get_settings():
    return {"success": True, "data": load_settings()}

@router.post("/settings")
def update_settings(settings: SettingsUpdate):
    save_settings(settings.dict())
    return {"success": True, "message": "Settings updated successfully"}
