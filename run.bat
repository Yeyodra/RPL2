@echo off
REM ============================================================
REM  YEYODRA - Hibernate + Swing
REM  Jalankan lewat Maven (bawaan NetBeans kalau tidak ada di PATH)
REM ============================================================
cd /d "%~dp0"

set "MVN="
where mvn >nul 2>nul && set "MVN=mvn"
if not defined MVN if exist "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" set "MVN=C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd"

if not defined MVN (
    echo Maven tidak ditemukan.
    echo Buka project ini di NetBeans lalu klik Run (F6).
    pause
    exit /b
)

echo Menjalankan Yeyodra (mvn compile exec:java)...
call "%MVN%" -q compile exec:java
pause
