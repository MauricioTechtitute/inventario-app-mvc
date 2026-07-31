#!/bin/bash
# Ejecuta la aplicacion con el conector de MySQL en el classpath.

CONECTOR="lib/mysql-connector-j-8.4.0.jar"

if [ ! -f "$CONECTOR" ]; then
    echo ""
    echo "ERROR: No se encontro $CONECTOR"
    echo "Descargalo desde:"
    echo "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar"
    echo "y colocalo dentro de la carpeta lib/"
    exit 1
fi

if [ ! -f "bin/com/inventario/app/Main.class" ]; then
    echo ""
    echo "ERROR: El proyecto no esta compilado todavia."
    echo "Ejecuta primero: ./compilar.sh"
    exit 1
fi

java -cp "bin:$CONECTOR" com.inventario.app.Main
