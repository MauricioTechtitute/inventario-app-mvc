@echo off
REM Ejecuta la aplicacion con el conector de MySQL en el classpath.
setlocal

set CONECTOR=lib\mysql-connector-j-8.4.0.jar

if not exist %CONECTOR% (
    echo.
    echo ERROR: No se encontro %CONECTOR%
    echo Descargalo desde:
    echo https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar
    echo y colocalo dentro de la carpeta lib\
    exit /b 1
)

if not exist bin\com\inventario\app\Main.class (
    echo.
    echo ERROR: El proyecto no esta compilado todavia.
    echo Ejecuta primero: compilar.bat
    exit /b 1
)

java -cp "bin;%CONECTOR%" com.inventario.app.Main
endlocal
