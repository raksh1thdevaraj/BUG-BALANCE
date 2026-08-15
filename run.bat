@echo off
setlocal enableextensions

if /i "%~1"=="--docker" (
    echo [INFO] Starting BugBalance stack via Docker Compose...
    call docker-compose up --build
    exit /b
)

echo ==============================================================================
echo    BugBalance - Windows Multi-Service Launch Script
echo ==============================================================================
echo [INFO] Checking local dependencies...

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java runtime is missing or not found in PATH.
    pause
    exit /b 1
)

where mvn >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Maven build tool is missing or not found in PATH.
    pause
    exit /b 1
)

where node >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Node.js is missing or not found in PATH.
    pause
    exit /b 1
)

where python >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Python interpreter is missing or not found in PATH.
    pause
    exit /b 1
)

echo.
echo [INFO] Starting ML Service (FastAPI) on http://localhost:8000...
start "BugBalance - ML Service (8000)" cmd /k "cd /d "%~dp0ml-service" && python api.py"

echo [INFO] Starting Backend Service (Spring Boot) on http://localhost:8080...
start "BugBalance - Backend (8080)" cmd /k "cd /d "%~dp0backend" && mvn spring-boot:run"

echo [INFO] Starting Frontend Service (React / Vite) on http://localhost:3000...
start "BugBalance - Frontend (3000)" cmd /k "cd /d "%~dp0frontend" && npm run dev"

echo.
echo ==============================================================================
echo    BugBalance Services Initialized ^& Running in Separate Windows!
echo ==============================================================================
echo   - Frontend App:      http://localhost:3000
echo   - Backend REST API:  http://localhost:8080
echo   - Swagger UI Docs:   http://localhost:8080/swagger-ui.html
echo   - ML Service API:    http://localhost:8000
echo ==============================================================================
echo.
pause
