@echo off
cd /d "%~dp0"

set "PY=.venv\Scripts\python.exe"
if exist "%PY%" goto run
if exist "..\ai-service\.venv\Scripts\python.exe" (
    set "PY=..\ai-service\.venv\Scripts\python.exe"
    goto run
)

echo [setup] First run: creating venv and installing dependencies (needs internet, a few minutes)...
py -3 -m venv .venv 2>nul
if not exist ".venv\Scripts\python.exe" python -m venv .venv
if not exist ".venv\Scripts\python.exe" (
    echo [error] Python not found. Install Python 3.10+ and check "Add to PATH", then retry.
    pause
    exit /b 1
)
set "PY=.venv\Scripts\python.exe"
"%PY%" -m pip install --upgrade pip
"%PY%" -m pip install -r requirements.txt
if errorlevel 1 (
    echo [error] Dependency install failed. Check your network and retry.
    pause
    exit /b 1
)

:run
echo [start] Open http://127.0.0.1:8000 in your browser. Press Ctrl+C to quit.
"%PY%" server.py
