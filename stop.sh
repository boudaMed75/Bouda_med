#!/bin/bash

PID_FILE="app.pid"
JAR_PATH="target/company-0.0.1-SNAPSHOT.jar"

echo "=========================================="
echo "Stopping Application"
echo "=========================================="

if [ -f $PID_FILE ]; then
  PID=$(cat $PID_FILE)
  if ps -p $PID > /dev/null; then
    echo "Stopping process (PID: $PID)..."
    kill $PID
    rm $PID_FILE
    echo "Application stopped."
  else
    echo "Process (PID: $PID) not found. Removing stale PID file."
    rm $PID_FILE
  fi
else
  # Fallback to searching by jar name
  PID=$(pgrep -f "$JAR_PATH")
  if [ ! -z "$PID" ]; then
      echo "PID file not found, but process found (PID: $PID). Stopping..."
      kill $PID
      echo "Application stopped."
  else
      echo "No running application found."
  fi
fi
echo "=========================================="
