from sqlalchemy import Column, Integer, String, Date, Time, ForeignKey, LargeBinary
from sqlalchemy.orm import relationship
from ..database import Base

class Student(Base):
    __tablename__ = "students"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String, index=True)
    roll_no = Column(String, unique=True, index=True)
    class_name = Column(String)
    # face_encoding = Column(LargeBinary) # Deprecated in favor of StudentImage table

    attendance_records = relationship("Attendance", back_populates="student")
    images = relationship("StudentImage", back_populates="student")

class StudentImage(Base):
    __tablename__ = "student_images"

    id = Column(Integer, primary_key=True, index=True)
    student_id = Column(Integer, ForeignKey("students.id"))
    image_data = Column(LargeBinary)

    student = relationship("Student", back_populates="images")

class Attendance(Base):
    __tablename__ = "attendance"

    id = Column(Integer, primary_key=True, index=True)
    student_id = Column(Integer, ForeignKey("students.id"))
    date = Column(Date, index=True)
    time = Column(Time)
    status = Column(String)  # e.g., "Present"

    student = relationship("Student", back_populates="attendance_records")
