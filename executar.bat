@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

set "JAVAC=javac"
set "JAVA=java"

where javac >nul 2>nul
if errorlevel 1 (
    for /d %%D in ("%USERPROFILE%\.jdks\*" "C:\Program Files\Java\*" "C:\Program Files\Eclipse Adoptium\*") do (
        if exist "%%D\bin\javac.exe" (
            set "JAVAC=%%D\bin\javac.exe"
            set "JAVA=%%D\bin\java.exe"
        )
    )
)

if not exist out mkdir out
echo Compilando BadPlay...
dir /s /b src\*.java > sources.txt
"%JAVAC%" -encoding UTF-8 -d out @sources.txt
del sources.txt

if errorlevel 1 (
    echo Erro na compilacao!
    pause
    exit /b 1
)

echo Executando BadPlay...
"%JAVA%" -cp out com.badplay.Main
