@echo off
title FinRisk Pro  ^|  Compile
color 0A

set JAVA_HOME=C:\Program Files\Microsoft\jdk-21.0.10.7-hotspot
set PATH=%JAVA_HOME%\bin;%PATH%
set JAVAFX_LIB=lib\javafx-sdk-21.0.5\lib
set EXTRA_CP=lib\sqlite-jdbc-3.43.0.0.jar;lib\json-20231013.jar

echo =====================================================
echo   Financial Risk Modeling App  ^|  Compiler
echo =====================================================
echo.

if not exist "%JAVAFX_LIB%" ( echo [ERROR] JavaFX SDK missing. & goto :fail )
if not exist "lib\sqlite-jdbc-3.43.0.0.jar" ( echo [ERROR] sqlite-jdbc JAR missing. & goto :fail )
if not exist "lib\json-20231013.jar" ( echo [ERROR] json JAR missing. & goto :fail )
if not exist out\classes mkdir out\classes

echo Compiling all sources...
echo.

javac ^
  --module-path "%JAVAFX_LIB%" ^
  --add-modules javafx.controls,javafx.graphics ^
  -cp "%EXTRA_CP%" ^
  -d out\classes ^
  src\main\java\com\javapbl\model\User.java ^
  src\main\java\com\javapbl\model\Investment.java ^
  src\main\java\com\javapbl\model\RiskResult.java ^
  src\main\java\com\javapbl\model\LiveInvestment.java ^
  src\main\java\com\javapbl\service\RiskCalculator.java ^
  src\main\java\com\javapbl\data\HardcodedData.java ^
  src\main\java\com\javapbl\db\DatabaseManager.java ^
  src\main\java\com\javapbl\db\UserRepository.java ^
  src\main\java\com\javapbl\db\InvestmentRepository.java ^
  src\main\java\com\javapbl\db\DatabaseSeeder.java ^
  src\main\java\com\javapbl\api\CryptoApiService.java ^
  src\main\java\com\javapbl\api\StockApiService.java ^
  src\main\java\com\javapbl\api\MarketDataService.java ^
  src\main\java\com\javapbl\controller\DashboardController.java ^
  src\main\java\com\javapbl\controller\RiskAnalyzerController.java ^
  src\main\java\com\javapbl\ui\DashboardScreen.java ^
  src\main\java\com\javapbl\ui\RiskAnalyzerScreen.java ^
  src\main\java\com\javapbl\ui\MainApp.java ^
  src\main\java\com\javapbl\Main.java

if %ERRORLEVEL% neq 0 goto :fail

echo Copying resources...
xcopy /Y /E /Q src\main\resources\* out\classes\ >nul 2>&1

echo.
echo =====================================================
echo  [BUILD SUCCESS]  Run with: run.bat
echo =====================================================
echo.
pause & exit /b 0

:fail
echo.
echo =====================================================
echo  [BUILD FAILED]  Check errors above.
echo =====================================================
echo.
pause & exit /b 1
