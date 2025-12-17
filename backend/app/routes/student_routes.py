from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from pydantic import BaseModel
from ..database import get_db
from ..models import models
from ..services import face_service
import cv2
import numpy as np

from typing import List

router = APIRouter()

class StudentCreate(BaseModel):
    name: str
    roll_no: str
    class_name: str
    face_images: List[str]  # List of Base64 strings

class StudentResponse(BaseModel):
    id: int
    name: str
    roll_no: str
    class_name: str

@router.post("/register")
def register_student(student: StudentCreate, db: Session = Depends(get_db)):
    # Check if roll number exists
    existing_student = db.query(models.Student).filter(models.Student.roll_no == student.roll_no).first()
    if existing_student:
        return {"success": False, "message": "Roll number already registered", "data": None}

    processed_faces = []
    
    # Process and Check Faces
    for base64_img in student.face_images:
        face_img = face_service.get_face_image_from_base64(base64_img)
        if face_img is not None:
            # Check if face is already registered
            recognized_id = face_service.recognize_face(face_img)
            if recognized_id:
                existing_user = db.query(models.Student).filter(models.Student.id == recognized_id).first()
                if existing_user:
                     return {
                        "success": False, 
                        "message": f"Face already registered as {existing_user.name} (Roll: {existing_user.roll_no})", 
                        "data": None
                    }
            
            processed_faces.append(face_img)

    if not processed_faces:
         return {"success": False, "message": "No valid faces detected in any photo", "data": None}

    # Create Student Record
    new_student = models.Student(
        name=student.name,
        roll_no=student.roll_no,
        class_name=student.class_name
    )
    db.add(new_student)
    db.commit()
    db.refresh(new_student)

    # Save Images
    for face_img in processed_faces:
        success, encoded_img = cv2.imencode('.jpg', face_img)
        if success:
            face_bytes = encoded_img.tobytes()
            new_image = models.StudentImage(
                student_id=new_student.id,
                image_data=face_bytes
            )
            db.add(new_image)
    
    db.commit()
    
    # Retrain recognizer with new data
    all_students = db.query(models.Student).all()
    face_service.train_recognizer(all_students)

    return {
        "success": True, 
        "message": f"Student registered successfully with {len(processed_faces)} images", 
        "data": {
            "id": new_student.id,
            "name": new_student.name,
            "roll_no": new_student.roll_no
        }
    }

@router.get("/list")
def list_students(db: Session = Depends(get_db)):
    students = db.query(models.Student).all()
    data = [
        {"id": s.id, "name": s.name, "roll_no": s.roll_no, "class": s.class_name}
        for s in students
    ]
    return {"success": True, "message": "Students retrieved", "data": data}

@router.delete("/{student_id}")
def delete_student(student_id: int, db: Session = Depends(get_db)):
    student = db.query(models.Student).filter(models.Student.id == student_id).first()
    if not student:
        return {"success": False, "message": "Student not found", "data": None}
    
    # Delete related images
    db.query(models.StudentImage).filter(models.StudentImage.student_id == student_id).delete()
    
    # Delete related attendance
    db.query(models.Attendance).filter(models.Attendance.student_id == student_id).delete()
    
    # Delete student
    db.delete(student)
    db.commit()
    
    # Retrain recognizer
    all_students = db.query(models.Student).all()
    face_service.train_recognizer(all_students)
    
    return {"success": True, "message": "Student deleted successfully"}
