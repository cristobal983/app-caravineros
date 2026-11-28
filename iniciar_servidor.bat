@echo off
title Servidor Spring Boot ESFOCAR
cd /d "%~dp0backend"
echo ========================================================
echo Iniciando Microservicio Spring Boot ESFOCAR (Puerto 8080)
echo ========================================================
..\gradlew.bat bootRun
pause
