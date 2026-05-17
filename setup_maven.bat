@echo off
chcp 65001 > nul
echo =============================================
echo   Cai dat Maven cho Planet Satellite App
echo =============================================

:: Kiem tra neu Maven da ton tai
if exist "D:\ooad\maven\apache-maven-3.9.6\bin\mvn.cmd" (
    echo [OK] Maven da duoc cai dat tai D:\ooad\maven\apache-maven-3.9.6
    pause
    exit /b 0
)

:: Tai Maven
echo [INFO] Dang tai Apache Maven 3.9.6...
powershell -Command "Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip' -OutFile 'D:\ooad\maven.zip' -UseBasicParsing"
if errorlevel 1 (
    echo [LOI] Khong the tai Maven. Kiem tra ket noi internet.
    pause
    exit /b 1
)

:: Giai nen
echo [INFO] Dang giai nen...
powershell -Command "Expand-Archive -Path 'D:\ooad\maven.zip' -DestinationPath 'D:\ooad\maven' -Force"
del "D:\ooad\maven.zip"

echo.
echo [OK] Maven da duoc cai dat thanh cong!
echo     Duong dan: D:\ooad\maven\apache-maven-3.9.6
echo.
echo Chay run.bat de khoi dong ung dung.
pause
