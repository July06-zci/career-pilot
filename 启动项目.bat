@echo off
title CareerPilot Launcher

set "ROOT=%~dp0"
set "FRONTEND=%ROOT%frontend"

echo ============================================
echo   CareerPilot - AI Job Platform
echo ============================================
echo.

mysqladmin -uroot -p1234 ping >nul 2>&1
if errorlevel 1 (
  echo [ERROR] MySQL is not running. Start MySQL first.
  pause
  exit /b 1
)
echo [OK] MySQL is running

netstat -ano | findstr ":8080" | findstr "LISTENING" >nul
if not errorlevel 1 (
  echo [INFO] Port 8080 in use, skip backend.
  set "SKIP_BACKEND=1"
)

netstat -ano | findstr ":5173" | findstr "LISTENING" >nul
if not errorlevel 1 (
  echo [INFO] Port 5173 in use, skip frontend.
  set "SKIP_FRONTEND=1"
)

if not defined SKIP_BACKEND (
  echo [START] Backend Spring Boot on port 8080 ...
  start "CareerPilot-Backend" cmd /k "cd /d "%ROOT%" && mvn -q -DskipTests spring-boot:run"
)

if not defined SKIP_FRONTEND (
  echo [START] Frontend Vite on port 5173 ...
  start "CareerPilot-Frontend" cmd /k "cd /d "%FRONTEND%" && npm run dev"
)

echo.
echo --------------------------------------------
echo  Backend needs 5-10s, frontend about 1s.
echo  Then open: http://localhost:5173
echo.
echo  Test accounts:
echo    Candidate  interview_test_1201 / test123456
echo    Recruiter  match_hr_1201       / test123456
echo --------------------------------------------
echo.
echo Waiting for services, browser will open automatically...

set /a COUNT=0
:WAITLOOP
curl -s http://localhost:8080/api/jobs -m 1 >nul 2>&1
if not errorlevel 1 (
  curl -s http://localhost:5173/ -m 1 >nul 2>&1
  if not errorlevel 1 (
    echo [OK] Services ready, opening browser...
    start "" "http://localhost:5173"
    goto DONE
  )
)
set /a COUNT+=1
if %COUNT% GEQ 60 (
  echo [WARN] Timeout. Check the two launcher windows.
  goto DONE
)
timeout /t 1 >nul
goto WAITLOOP

:DONE
echo.
echo You can close this window. Keep backend/frontend windows running.
pause
