@echo off
chcp 65001 >nul
REM ============================================
REM Script para compilar y ejecutar CafeteriaPOS
REM ============================================

SET PROJECT_ROOT=%CD%
SET JAVAFX_LIB=%PROJECT_ROOT%\target\javafx-sdk-21.0.2\lib
SET GSON=%PROJECT_ROOT%\target\dependency\gson-2.10.1.jar

echo Compilando...

REM Generar lista de archivos fuente
dir /s /b "%PROJECT_ROOT%\src\*.java" > "%PROJECT_ROOT%\sources.txt"

REM Compilar con wildcards en classpath
javac -d target\classes -cp "%JAVAFX_LIB%\javafx.base.jar;%JAVAFX_LIB%\javafx.controls.jar;%JAVAFX_LIB%\javafx.fxml.jar;%JAVAFX_LIB%\javafx.graphics.jar;%JAVAFX_LIB%\javafx.media.jar;%JAVAFX_LIB%\javafx.swing.jar;%JAVAFX_LIB%\javafx.web.jar;%GSON%" -encoding UTF-8 @"%PROJECT_ROOT%\sources.txt"

if errorlevel 1 (
    echo Error en compilacion!
    pause
    exit /b 1
)

echo Copiando recursos...
if exist "%PROJECT_ROOT%\src\main\resources" (
    xcopy /E /Y "%PROJECT_ROOT%\src\main\resources\*" "%PROJECT_ROOT%\target\classes\" >nul 2>&1
)

echo.
echo Ejecutando...
echo.
java --module-path="%JAVAFX_LIB%" --add-modules=javafx.controls,javafx.fxml -cp "target\classes;%JAVAFX_LIB%\javafx.base.jar;%JAVAFX_LIB%\javafx.controls.jar;%JAVAFX_LIB%\javafx.fxml.jar;%JAVAFX_LIB%\javafx.graphics.jar;%JAVAFX_LIB%\javafx.media.jar;%JAVAFX_LIB%\javafx.swing.jar;%JAVAFX_LIB%\javafx.web.jar;%GSON%" com.cafeteria.pos.MainApp
