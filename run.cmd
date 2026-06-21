@echo off
REM ================================================
REM Script para ejecutar la API de Polizas
REM Usa Java 21 localmente sin modificar el sistema
REM ================================================

set JAVA_HOME=C:\Program Files\Java\jdk-21.0.10
set PATH=%JAVA_HOME%\bin;%PATH%

echo.
echo  ==========================================
echo   API de Gestion de Polizas de Arrendamiento
echo  ==========================================
echo   Java : %JAVA_HOME%
echo   URL  : http://localhost:8080
echo   H2   : http://localhost:8080/h2-console
echo  ==========================================
echo.

call mvnw.cmd spring-boot:run
