@echo off
cd /d "%~dp0"
echo Compilando y ejecutando Ciudad Conduccion (Etapa 4)...
mvn compile exec:exec
pause
