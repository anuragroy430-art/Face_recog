from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from .database import engine, Base, SessionLocal
from .routes import student_routes, attendance_routes, analytics_routes
from .services import face_service
from .models import models

# Create tables
Base.metadata.create_all(bind=engine)

app = FastAPI(title="Face Recognition Attendance System")

@app.on_event("startup")
def startup_event():
    db = SessionLocal()
    try:
        students = db.query(models.Student).all()
        if students:
            print(f"Training recognizer with {len(students)} students...")
            face_service.train_recognizer(students)
    finally:
        db.close()

# CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Include Routes
app.include_router(student_routes.router, prefix="/students", tags=["Students"])
app.include_router(attendance_routes.router, prefix="/attendance", tags=["Attendance"])
app.include_router(analytics_routes.router, prefix="/analytics", tags=["Analytics"])

@app.get("/")
def read_root():
    return {"message": "Welcome to Face Recognition Attendance API"}
