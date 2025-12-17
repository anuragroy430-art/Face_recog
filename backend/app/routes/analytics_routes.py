from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session
from sqlalchemy import func
from ..database import get_db
from ..models import models

router = APIRouter()

@router.get("/class-distribution")
def get_class_distribution(db: Session = Depends(get_db)):
    """
    Returns the total number of attendance records per class.
    """
    results = db.query(models.Student.class_name, func.count(models.Attendance.id))\
        .join(models.Attendance, models.Student.id == models.Attendance.student_id)\
        .group_by(models.Student.class_name)\
        .all()
    
    data = [{"class_name": r[0], "count": r[1]} for r in results]
    return {"success": True, "data": data}

@router.get("/top-students")
def get_top_students(db: Session = Depends(get_db)):
    """
    Returns the top 5 students with the most attendance.
    """
    results = db.query(models.Student.name, models.Student.class_name, func.count(models.Attendance.id).label("total"))\
        .join(models.Attendance, models.Student.id == models.Attendance.student_id)\
        .group_by(models.Student.id)\
        .order_by(func.count(models.Attendance.id).desc())\
        .limit(5)\
        .all()
    
    data = [{"name": r[0], "class_name": r[1], "count": r[2]} for r in results]
    return {"success": True, "data": data}
