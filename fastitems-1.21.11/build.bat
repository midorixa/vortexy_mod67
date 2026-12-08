@echo off
REM Voraussetzung: JDK 21 und Gradle (9.x) im PATH
gradle build
echo.
echo Fertige JAR: build\libs\vortex_mod-1.7.0+1.21.11.jar
pause
