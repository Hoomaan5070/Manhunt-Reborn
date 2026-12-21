@echo off
setlocal
where gradle >nul 2>nul
if errorlevel 1 (
  echo ERROR: Gradle was not found in PATH.
  echo Install Gradle 9.9 or open this folder in IntelliJ IDEA and use its Gradle panel.
  pause
  exit /b 1
)
gradle --version
gradle clean build
if errorlevel 1 (
  echo.
  echo BUILD FAILED. Copy the complete error output before changing anything.
  pause
  exit /b 1
)
echo.
echo BUILD SUCCESSFUL.
echo Output: build\libs\manhunt-0.2.0.jar
pause
