@echo off
REM Compila el proyecto con javac puro, sin Maven.
setlocal

if not exist bin mkdir bin

echo Buscando archivos .java...
dir /s /b src\main\java\*.java > sources.txt

echo Compilando...
javac -d bin -encoding UTF-8 @sources.txt
if errorlevel 1 (
    echo.
    echo *** La compilacion fallo. Revisa los errores de arriba. ***
    del sources.txt
    exit /b 1
)
del sources.txt

echo Copiando archivos de configuracion (.properties)...
copy /Y src\main\resources\*.properties bin\ >nul

echo.
echo Compilacion exitosa. Los .class quedaron en la carpeta bin\
echo Ahora ejecuta: ejecutar.bat
endlocal
