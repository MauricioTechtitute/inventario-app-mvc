# Inventario App (MVC, Java puro + MySQL/XAMPP, sin Maven)

Proyecto Java **simple y elemental** para practicar los temas del curso
Oracle Java SE (D102474GC10), aplicados a un dominio de inventarios mínimo:
Almacenes, Productos, Movimientos (entrada/salida de stock), Costos de
movimiento e Items de catálogo (Perecederos, Lotes, Promociones).

Organizado en **Modelo - Vista - Controlador**. Se compila y ejecuta
solo con `javac`/`java` del JDK. No usa Maven ni ningún otro gestor de
dependencias — es lo mínimo posible: código Java + un único archivo
`.jar` externo (el driver de MySQL) puesto a mano.

## Organización MVC

```
com.inventario.app
├── modelo                  → MODELO (entidades, reglas de negocio, datos)
│   ├── Almacen, Producto, Movimiento, TipoMovimiento, Trasladable
│   ├── ItemCatalogo, ItemPerecedero, ItemLote, ItemPromocion
│   ├── excepciones/        → StockInsuficienteException, CantidadInvalidaException
│   ├── servicio/           → CostoMovimientoService, Repositorio<T>,
│   │                          CalculadoraCosto, Auditable, AuditorReflexion
│   ├── persistencia/       → ConexionBD y los *DAO (JDBC hacia MySQL)
│   ├── concurrencia/       → ProcesadorMovimientos (ExecutorService)
│   └── io/                 → RespaldoIO (NIO.2 + serialización)
├── vista                   → VISTA: VistaConsola, único lugar del
│                              proyecto que hace System.out / muestra datos
├── controlador              → CONTROLADOR: InventarioController, coordina
│                              Modelo y Vista, sin reglas de negocio propias
├── i18n                    → Mensajes (ResourceBundle, usado por la Vista)
└── Main.java                → arma las 3 capas y arranca el Controlador
```

**Regla que se respetó:** el Modelo nunca imprime nada (ni siquiera
`AuditorReflexion`, que solo devuelve una lista de datos); todo lo que
se muestra en pantalla pasa por `VistaConsola`. El Controlador es el
único que conoce tanto al Modelo como a la Vista.

## Qué tema cubre cada parte del código

| Tema del curso | Dónde está |
|---|---|
| Java OOP Review | `modelo/ItemCatalogo.java`, `modelo/Almacen.java`, `modelo/Producto.java` |
| Exception Handling and Assertions | `modelo/excepciones/*`, `assert` en `Producto.java` |
| Java Interfaces (default/private) | `modelo/Trasladable.java` |
| Collections and Generics | `modelo/servicio/Repositorio.java` |
| Functional Interfaces / Lambdas | `modelo/servicio/CalculadoraCosto.java`, `CostoMovimientoService.java` |
| Collections, Streams, and Filters | `modelo/servicio/CostoMovimientoService.java` |
| Terminal Operations: Collectors | `CostoMovimientoService.java` (`groupingBy`, `summingDouble`) |
| The Module System | `extra/module-info.java.ejemplo` (ver nota abajo) |
| Concurrency | `modelo/concurrencia/ProcesadorMovimientos.java` (`ExecutorService`, métodos `synchronized`) |
| Parallel Streams | `CostoMovimientoService.totalCantidadesParalelo` |
| Creating Custom Streams (Spliterator) | `modelo/Almacen.java` (`ProductoSpliterator`) |
| Java I/O (NIO.2, Serialization) | `modelo/io/RespaldoIO.java` (extracto de texto + respaldo `.dat`) |
| Secure Coding Guidelines / Security | `modelo/persistencia/*DAO.java` (uso exclusivo de `PreparedStatement`) |
| Building Database Applications with JDBC | paquete `modelo/persistencia/` completo |
| Localization | `i18n/Mensajes.java`, `resources/mensajes_es.properties`, `mensajes_en.properties` |
| Annotations | `modelo/servicio/Auditable.java` + `AuditorReflexion.java` |
| Patrón MVC (organización general) | `vista/VistaConsola.java`, `controlador/InventarioController.java`, `Main.java` |

## Requisitos

- JDK 17 o superior (`java -version`, `javac -version`)
- XAMPP con MySQL activo (para probar la persistencia)
- El driver JDBC de MySQL, descargado a mano (ver paso 2)

**No necesitas Maven ni internet para compilar el código Java.** Solo
hace falta internet una vez, para bajar el driver de MySQL.

## Paso 1: Base de datos

1. Abre el Panel de Control de XAMPP e inicia **MySQL**.
2. Entra a `http://localhost/phpmyadmin`.
3. **Importar** → selecciona `sql/schema.sql` → Ejecutar.
4. Verifica que exista la base `inventario` con las tablas `almacenes`,
   `productos`, `movimientos`, `items_catalogo`, `costos_movimiento`.
5. Si tu usuario/clave de MySQL no son los de XAMPP por defecto
   (`root` sin clave), ajústalos en `src/main/resources/config.properties`.

## Paso 2: Descargar el driver de MySQL (una sola vez)

Descarga este archivo:
https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar

y colócalo dentro de la carpeta `lib/` del proyecto, con ese mismo
nombre exacto: `lib/mysql-connector-j-8.4.0.jar`.

(Es el único archivo externo que necesita el proyecto. No es "un
paquete de Maven": es simplemente un `.jar` — una librería Java común
y corriente — que se agrega al classpath a mano, igual que cualquier
`.jar` de terceros.)

## Paso 3: Compilar

En Windows, dentro de la carpeta del proyecto:
```
compilar.bat
```

En Linux/Mac:
```
chmod +x compilar.sh ejecutar.sh
./compilar.sh
```

Esto compila todos los `.java` dentro de `bin/` y copia los `.properties`
(mensajes e idioma, configuración de conexión) al mismo lugar.

## Paso 4: Ejecutar

Windows:
```
ejecutar.bat
```

Linux/Mac:
```
./ejecutar.sh
```

## Qué revisar en la salida de consola

Deberías ver, en este orden:
1. Título y métodos auditables (`reabastecer`, `despachar`).
2. Un mensaje de "movimiento fallido" (es a propósito, prueba de stock insuficiente).
3. Stock actualizado, items de catálogo creados, agrupación de movimientos, totales.
4. Stock final tras el procesamiento concurrente.
5. Mensaje de extracto/respaldo generados (revisa que aparezcan los
   archivos `extracto_P-001.txt` y `respaldo_movimientos.dat` en la
   carpeta donde ejecutaste el programa).
6. **La línea clave**: `Datos guardados correctamente en MySQL (inventario).`
   Si en cambio ves `Error al conectar con la base de datos: ...`, revisa
   la tabla de fallos comunes más abajo.

## Confirmar en phpMyAdmin

- Tabla `almacenes`: debe aparecer "Almacen Central".
- Tabla `productos`: deben aparecer `P-001` y `P-002`.
- Tabla `movimientos`: deben aparecer los movimientos de la demo.
- Tabla `items_catalogo`: deben aparecer Perecedero, Lote y Promoción.

## Importante: la demo no es repetible sin limpiar

Si ejecutas el programa una segunda vez, va a intentar insertar de
nuevo los mismos productos (`P-001`, `P-002`), que son llave primaria,
y va a fallar con un error de duplicado — es normal. Antes de cada
prueba nueva, en phpMyAdmin (pestaña SQL) ejecuta, en este orden:
```sql
DELETE FROM movimientos; DELETE FROM items_catalogo; DELETE FROM productos; DELETE FROM almacenes;
```

## Tabla rápida de errores comunes

| Mensaje / síntoma | Causa probable | Solución |
|---|---|---|
| `'javac' no se reconoce...` | El JDK no está en el PATH | Reinstala el JDK marcando "Add to PATH", o agrega manualmente `...\jdk-17\bin` al PATH |
| `Communications link failure` / `Connection refused` | MySQL de XAMPP no está corriendo | Enciende MySQL en el panel de XAMPP |
| `Access denied for user 'root'@'localhost'` | Usuario/clave no coincide | Ajusta `config.properties` |
| `Unknown database 'inventario'` | No importaste `schema.sql` | Repite el Paso 1 |
| `No suitable driver found` | Falta el `.jar` del conector o el nombre no coincide | Repite el Paso 2, revisa el nombre exacto del archivo |
| `Duplicate entry 'P-001' for key 'PRIMARY'` | Ya corriste la app antes y no limpiaste las tablas | Ver sección anterior |
| `Public Key Retrieval is not allowed` | Configuración de autenticación MySQL 8 | Agrega `&allowPublicKeyRetrieval=true` a la URL en `config.properties` |

## Nota sobre `extra/module-info.java.ejemplo`

El tema **The Module System** del curso se documenta con un
`module-info.java` de ejemplo dentro de `extra/`, pero **no se usa en
la compilación normal** (`compilar.bat`/`compilar.sh` no lo tocan) para
mantener todo simple con compilación por classpath. Si quieres
experimentar con módulos Java de verdad, copia ese archivo a
`src/main/java/module-info.java` y compila con `--module-source-path`
en vez de los scripts incluidos; es un ejercicio aparte, no hace falta
para que el proyecto funcione.
