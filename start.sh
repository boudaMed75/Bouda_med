#!/bin/bash

# Configuration
APP_NAME="company"
JAR_PATH="target/company-0.0.1-SNAPSHOT.jar"
PID_FILE="app.pid"
LOG_FILE="app.log"

echo "=========================================="
echo "Starting $APP_NAME Deployment"
echo "=========================================="

# 1. Load Environment Variables from .env
if [ -f .env ]; then
  echo "Loading environment variables from .env..."
  export $(grep -v '^#' .env | xargs)
else
  echo "Warning: .env file not found. Proceeding with existing environment."
fi

# 2. Build the Application
echo "Building the application..."
./mvnw clean package -DskipTests

if [ $? -ne 0 ]; then
  echo "Build failed! Aborting."
  exit 1
fi

echo "Build successful."

# 3. Stop existing instance if running (Check PID file)
if [ -f $PID_FILE ]; then
  PID=$(cat $PID_FILE)
  if ps -p $PID > /dev/null; then
    echo "Stopping currently running instance (PID: $PID)..."
    kill $PID
    sleep 5
  else
    echo "Found PID file but process is not running. Cleaning up."
  fi
  rm $PID_FILE
fi

# Double check via pgrep to be safe
EXISTING_PID=$(pgrep -f "$JAR_PATH")
if [ ! -z "$EXISTING_PID" ]; then
    echo "Found running process via pgrep (PID: $EXISTING_PID). Killing it..."
    kill $EXISTING_PID
    sleep 5
fi


# 4. Start the Application
echo "Starting application..."
nohup java -jar $JAR_PATH > $LOG_FILE 2>&1 &

NEW_PID=$!
echo $NEW_PID > $PID_FILE

echo "Application started! (PID: $NEW_PID)"
echo "Logs are being written to $LOG_FILE"
echo "=========================================="
