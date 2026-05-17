@echo off
chcp 65001 > nul
echo =============================================
echo   Planet Satellite Simulation - Chay ung dung
echo =============================================
echo.

:: Kiem tra Java
java -version >nul 2>&1
if errorlevel 1 (
    echo [LOI] Khong tim thay Java! Hay cai Java 17 tro len.
    pause
    exit /b 1
)

echo [OK] Dang khoi dong ung dung qua Maven Wrapper...
echo.
call .\mvnw javafx:run
pause
