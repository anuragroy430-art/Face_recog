#!/bin/bash

# Get the absolute path of the script directory
DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

echo "=========================================="
echo "   Face Recognition Attendance System     "
echo "=========================================="

# 1. Start Backend
echo "[1/3] Starting Backend Server..."
cd "$DIR/backend"

# Run uvicorn in background
# We use python3 directly as per your environment
python3 -m uvicorn app.main:app --host 0.0.0.0 --port 8000 > "$DIR/backend.log" 2>&1 &
BACKEND_PID=$!
echo "      Backend running (PID: $BACKEND_PID)"
echo "      Logs: $DIR/backend.log"

# 2. Wait for backend to start
echo "[2/3] Waiting for server to initialize..."
sleep 3

# 3. Start Frontend
echo "[3/3] Launching Frontend Application..."
cd "$DIR/frontend"

# Check if JAR exists, if not, tell user to build
if [ ! -f "target/face-recognition-client-1.0-SNAPSHOT.jar" ]; then
    echo "      JAR file not found. Building project..."
    mvn clean package -DskipTests
fi

# Run the Java App
java -jar target/face-recognition-client-1.0-SNAPSHOT.jar

# 4. Cleanup when Java app closes
echo "=========================================="
echo "   Shutting down..."
kill $BACKEND_PID
echo "   Backend stopped."
echo "=========================================="
