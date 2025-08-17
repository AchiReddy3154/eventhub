@echo off
REM ============================================================
REM EventHub Clean Build & Tomcat Deploy Script
REM Usage:  deploy.bat [skipTests] [open]
REM   skipTests  -> skips running tests (optional)
REM   open       -> opens the application in default browser after start
REM Example: deploy.bat skipTests open
REM Requires: JAVA_HOME, CATALINA_HOME, Maven (mvn) on PATH
REM ============================================================

setlocal ENABLEDELAYEDEXPANSION

set APP_ARTIFACT=eventhub-1.0-SNAPSHOT
set WAR_FILE=target\%APP_ARTIFACT%.war
set MVN_CMD=mvn

REM -------- Validate environment --------
if "%JAVA_HOME%"=="" (
  echo [ERROR] JAVA_HOME not set.
  echo         Set JAVA_HOME and re-run.
  exit /b 1
)
if "%CATALINA_HOME%"=="" (
  echo [ERROR] CATALINA_HOME not set.
  echo         Set CATALINA_HOME to your Tomcat directory and re-run.
  exit /b 1
)

REM -------- Decide test skipping --------
set MVN_BUILD_GOAL=clean package
if /I "%1"=="skipTests" (
  set MVN_BUILD_GOAL=%MVN_BUILD_GOAL% -DskipTests
  shift
)

REM -------- Build --------
echo [INFO] Building WAR: %MVN_BUILD_GOAL%
%MVN_CMD% %MVN_BUILD_GOAL%
if errorlevel 1 (
  echo [ERROR] Maven build failed.
  exit /b 1
)

if not exist "%WAR_FILE%" (
  echo [ERROR] WAR not found: %WAR_FILE%
  exit /b 1
)

echo [INFO] WAR built: %WAR_FILE%

REM -------- Stop Tomcat (best-effort) --------
echo [INFO] Stopping Tomcat (if running)...
call "%CATALINA_HOME%\bin\shutdown.bat" >nul 2>&1
REM Wait a few seconds for shutdown
for /L %%i in (1,1,5) do (
  >nul ping 127.0.0.1 -n 2
)

REM -------- Remove old exploded app --------
set EXPLODED_DIR=%CATALINA_HOME%\webapps\%APP_ARTIFACT%
if exist "%EXPLODED_DIR%" (
  echo [INFO] Removing old exploded folder: %EXPLODED_DIR%
  rmdir /s /q "%EXPLODED_DIR%"
)

REM -------- Copy new WAR --------
echo [INFO] Deploying new WAR to Tomcat webapps
copy /Y "%WAR_FILE%" "%CATALINA_HOME%\webapps\" >nul
if errorlevel 1 (
  echo [ERROR] Failed to copy WAR to Tomcat webapps.
  exit /b 1
)

echo [INFO] WAR copied.

REM -------- Start Tomcat --------
echo [INFO] Starting Tomcat...
call "%CATALINA_HOME%\bin\startup.bat"
if errorlevel 1 (
  echo [ERROR] Tomcat startup script returned error.
  exit /b 1
)

REM -------- Basic wait --------
echo [INFO] Waiting for deployment (5s)...
for /L %%i in (1,1,5) do (
  >nul ping 127.0.0.1 -n 2
)

echo [INFO] Checking exploded deployment...
if exist "%EXPLODED_DIR%" (
  echo [INFO] Deployment folder present.
) else (
  echo [WARN] Exploded folder not yet present. Tomcat may still be unpacking.
)

REM -------- Open browser optionally --------
:check_open
if /I "%1"=="open" (
  echo [INFO] Opening application in browser...
  start "" "http://localhost:8080/%APP_ARTIFACT%/"
  shift
  goto check_open
)

REM -------- Done --------
echo.
echo [SUCCESS] Deployment complete.
echo URL: http://localhost:8080/%APP_ARTIFACT%/
echo Logs: %CATALINA_HOME%\logs\catalina.^<date^>.log

echo To tail log (PowerShell): Get-Content %CATALINA_HOME%\logs\catalina.%date:~-4%-%date:~3,2%-%date:~0,2%.log -Wait

echo.
endlocal
exit /b 0
