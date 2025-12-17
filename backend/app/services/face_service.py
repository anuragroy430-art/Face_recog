import cv2
import numpy as np
import base64
import io
from PIL import Image
import os

# Global recognizer and face detector
face_cascade = cv2.CascadeClassifier(cv2.data.haarcascades + 'haarcascade_frontalface_default.xml')
recognizer = cv2.face.LBPHFaceRecognizer_create()
is_trained = False

def get_face_image_from_base64(base64_string: str):
    try:
        if "," in base64_string:
            base64_string = base64_string.split(",")[1]
        
        image_data = base64.b64decode(base64_string)
        image = Image.open(io.BytesIO(image_data))
        image = image.convert('L') # Convert to grayscale for LBPH
        image_np = np.array(image, 'uint8')
        
        # Detect faces
        faces = face_cascade.detectMultiScale(image_np, scaleFactor=1.1, minNeighbors=5)
        if len(faces) == 0:
            return None
            
        # Crop the first face found
        (x, y, w, h) = faces[0]
        face_roi = image_np[y:y+h, x:x+w]
        return cv2.resize(face_roi, (100, 100)) # Resize for consistency
    except Exception as e:
        print(f"Error processing image: {e}")
        return None

def train_recognizer(students):
    """
    students: list of Student objects from DB (with images loaded)
    """
    global is_trained
    faces = []
    ids = []
    
    for student in students:
        for img_record in student.images:
            try:
                # Convert bytes back to numpy image
                nparr = np.frombuffer(img_record.image_data, np.uint8)
                img = cv2.imdecode(nparr, cv2.IMREAD_GRAYSCALE)
                if img is not None:
                    faces.append(img)
                    ids.append(student.id)
            except Exception as e:
                print(f"Error loading face for student {student.id}: {e}")

    if len(faces) > 0:
        recognizer.train(faces, np.array(ids))
        is_trained = True
        print(f"Recognizer trained successfully on {len(faces)} images")
    else:
        is_trained = False
        print("No data to train recognizer")

def recognize_face(face_image):
    global is_trained
    if not is_trained:
        return None
        
    try:
        # Predict returns (label, confidence)
        # Confidence: Lower is better for LBPH. 0 is perfect match.
        label, confidence = recognizer.predict(face_image)
        
        # Threshold for confidence (tune as needed, usually < 100 is a match)
        if confidence < 100:
            return label
        return None
    except Exception as e:
        print(f"Prediction error: {e}")
        return None
