@echo off
title FinRisk Pro  ^|  Running...
color 0B

set JAVA_HOME=C:\Program Files\Microsoft\jdk-21.0.10.7-hotspot
set PATH=%JAVA_HOME%\bin;%PATH%
set JAVAFX_LIB=lib\javafx-sdk-21.0.5\lib
set EXTRA_CP=lib\sqlite-jdbc-3.43.0.0.jar;lib\json-20231013.jar

echo =====================================================
echo   Financial Risk Modeling App  ^|  Launcher
echo =====================================================
echo.

if not exist out\classes\com\javapbl\Main.class (
    echo [ERROR] Not compiled. Run compile.bat first.
    pause & exit /b 1
)

echo Launching FinRisk Pro (Live Market Edition)...
echo.

java ^
  --module-path "%JAVAFX_LIB%" ^
  --add-modules javafx.controls,javafx.graphics ^
  -cp "out\classes;%EXTRA_CP%" ^
  com.javapbl.Main

pause
