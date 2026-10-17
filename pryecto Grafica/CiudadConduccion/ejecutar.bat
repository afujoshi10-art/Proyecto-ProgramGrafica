@echo off
cd /d "%~dp0CiudadConduccion"
echo Compilando y ejecutando Ciudad Conduccion (Etapa 4)...
mvn compile exec:exec
pause
