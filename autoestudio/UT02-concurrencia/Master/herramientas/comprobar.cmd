@echo off
rem Windows (CMD o doble clic). Ejemplo: herramientas\comprobar.cmd talleres S11
cd /d "%~dp0.."
where java >nul 2>nul || (echo Falta el JDK en PATH ^(JDK 17 o posterior^). & pause & exit /b 1)
java herramientas\Verificar.java %*
if "%~1"=="" pause
