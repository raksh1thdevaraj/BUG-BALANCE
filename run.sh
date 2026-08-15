#!/usr/bin/env bash
# ==============================================================================
# BugBalance - Multi-Service Launch Script
# Starts ML Service (FastAPI), Backend (Spring Boot), and Frontend (Vite/React)
# ==============================================================================

set -eo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Color constants
GREEN='\033[0;32m'
CYAN='\033[0;36m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

log_info() {
    echo -e "${CYAN}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Track background process IDs
PIDS=()

cleanup() {
    echo ""
    log_warn "Shutting down all running BugBalance services..."
    for pid in "${PIDS[@]}"; do
        if kill -0 "$pid" 2>/dev/null; then
            kill "$pid" 2>/dev/null || true
        fi
    done
    wait 2>/dev/null || true
    log_success "All BugBalance services stopped."
    exit 0
}

# Register traps for graceful shutdown
trap cleanup SIGINT SIGTERM EXIT

# ------------------------------------------------------------------------------
# 1. Option for Docker Compose Execution
# ------------------------------------------------------------------------------
if [[ "$1" == "--docker" ]]; then
    log_info "Starting BugBalance stack via Docker Compose..."
    exec docker-compose up --build
fi

# ------------------------------------------------------------------------------
# 2. Prerequisites Check
# ------------------------------------------------------------------------------
log_info "Checking local dependencies..."

if ! command -v java &> /dev/null; then
    log_error "Java runtime is missing or not found in PATH."
    exit 1
fi

if ! command -v mvn &> /dev/null; then
    log_error "Maven (mvn) build tool is missing or not found in PATH."
    exit 1
fi

if ! command -v node &> /dev/null || ! command -v npm &> /dev/null; then
    log_error "Node.js / npm environment is missing or not found in PATH."
    exit 1
fi

PYTHON_CMD=""
if command -v python3 &> /dev/null; then
    PYTHON_CMD="python3"
elif command -v python &> /dev/null; then
    PYTHON_CMD="python"
else
    log_error "Python interpreter is missing or not found in PATH."
    exit 1
fi

# ------------------------------------------------------------------------------
# 3. Start ML Service (Python / FastAPI) - Port 8000
# ------------------------------------------------------------------------------
log_info "Starting ML Service (FastAPI) on http://localhost:8000..."
(
    cd "$ROOT_DIR/ml-service"
    if [ -f "requirements.txt" ]; then
        $PYTHON_CMD -m pip install -q -r requirements.txt 2>/dev/null || true
    fi
    $PYTHON_CMD api.py
) &
PIDS+=($!)

# ------------------------------------------------------------------------------
# 4. Start Backend Service (Spring Boot) - Port 8080
# ------------------------------------------------------------------------------
log_info "Starting Backend Service (Spring Boot) on http://localhost:8080..."
(
    cd "$ROOT_DIR/backend"
    mvn spring-boot:run
) &
PIDS+=($!)

# ------------------------------------------------------------------------------
# 5. Start Frontend Service (React / Vite) - Port 3000 / 5173
# ------------------------------------------------------------------------------
log_info "Starting Frontend Service (React / Vite)..."
(
    cd "$ROOT_DIR/frontend"
    if [ ! -d "node_modules" ]; then
        log_info "Installing frontend dependencies..."
        npm install
    fi
    npm run dev
) &
PIDS+=($!)

# ------------------------------------------------------------------------------
# 6. Service Dashboard Info
# ------------------------------------------------------------------------------
echo ""
echo -e "${GREEN}======================================================${NC}"
echo -e "${GREEN}    BugBalance Services Initialized & Running!       ${NC}"
echo -e "${GREEN}======================================================${NC}"
echo -e "  • ${CYAN}Frontend App:${NC}      http://localhost:3000 (or http://localhost:5173)"
echo -e "  • ${CYAN}Backend REST API:${NC}  http://localhost:8080"
echo -e "  • ${CYAN}Swagger UI Docs:${NC}   http://localhost:8080/swagger-ui.html"
echo -e "  • ${CYAN}ML Service API:${NC}    http://localhost:8000"
echo -e "${GREEN}======================================================${NC}"
echo -e "Press ${YELLOW}Ctrl+C${NC} to stop all services simultaneously."
echo ""

# Block script execution and wait for processes
wait
