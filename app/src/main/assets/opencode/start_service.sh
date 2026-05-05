#!/data/data/com.opencode.android/files/usr/bin/sh
# OpenCode for Android - Service Start Script

OPENCODE_DIR="/data/data/com.opencode.android/files/usr/var/opencode"
LOG_FILE="$OPENCODE_DIR/service.log"

mkdir -p "$OPENCODE_DIR"

echo "[$(date)] Starting OpenCode service..." >> "$LOG_FILE"

# Check if opencode is available
if command -v opencode &> /dev/null; then
    echo "[$(date)] OpenCode CLI found, starting service..." >> "$LOG_FILE"
    opencode serve --port 8080 >> "$LOG_FILE" 2>&1 &
    echo "[$(date)] OpenCode service started on port 8080" >> "$LOG_FILE"
else
    echo "[$(date)] OpenCode CLI not found. Run setup_opencode.sh first." >> "$LOG_FILE"
    echo "[$(date)] Setting up basic environment..." >> "$LOG_FILE"
    # Set up a basic HTTP server as fallback
    if command -v python &> /dev/null; then
        cd "$OPENCODE_DIR"
        python -m http.server 8080 >> "$LOG_FILE" 2>&1 &
        echo "[$(date)] Basic HTTP server started on port 8080" >> "$LOG_FILE"
    fi
fi
