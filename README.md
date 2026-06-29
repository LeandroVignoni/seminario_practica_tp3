# CapitaLend — Sistema de Gestión Crediticia

## Requisitos
- Java 8 o superior
- MySQL corriendo en localhost:3306
- MySQL Connector/J (JAR del driver)

## Paso 1 — Base de datos
Ejecutar setup.sql en DBeaver antes de correr el programa.

## Paso 2 — Driver MySQL
Descargar mysql-connector-j-8.x.x.jar desde:
https://dev.mysql.com/downloads/connector/j/
Seleccionar Platform Independent → ZIP → extraer el .jar

## Paso 3 — VS Code
1. Instalar extensión: "Extension Pack for Java" (Microsoft)
2. Abrir la carpeta capitalend/ en VS Code
3. Crear carpeta lib/ dentro de capitalend/ y copiar el .jar del conector ahí
4. En VS Code: Ctrl+Shift+P → "Java: Configure Classpath"
   → Referenced Libraries → + → seleccionar el .jar de lib/
5. Abrir src/Main.java y presionar el botón Run (triángulo arriba a la derecha)

## Contraseña MySQL
Si tu root tiene contraseña, editarla en:
src/db/ConexionDB.java → línea: private static final String PASSWORD = "";

## Funcionalidades

### Algoritmos en Java (control)
- **Buscar solicitante por nombre** (opción 8): búsqueda lineal implementada en Java, recorriendo la lista en memoria (no usa `WHERE` de SQL).
- **Ordenar solicitudes por monto** (opción 9): ordenamiento por bubble sort de mayor a menor, implementado en Java (no usa `ORDER BY` ni `Collections.sort`).
- El listado de solicitudes usa un `Iterator` explícito (`hasNext()`/`next()`) para evidenciar el manejo directo de iteradores.

### Persistencia en archivos CSV (complementaria a MySQL)
Los archivos CSV **no reemplazan** la base de datos: MySQL sigue siendo la fuente de verdad. El CSV permite exportar y recuperar datos en un archivo portable.
La lógica de I/O está centralizada en `src/util/GestorArchivos.java`
(`BufferedWriter`/`FileWriter` para escribir y `BufferedReader`/`FileReader` para leer), siguiendo el mismo criterio de separación de responsabilidades que los DAO.

- **Exportar solicitudes a CSV** (opción 10): elige la ubicación con `JFileChooser`
  y guarda todas las solicitudes (con cabecera) en un archivo `.csv`.
- **Importar solicitudes desde CSV** (opción 11): elige un archivo con `JFileChooser`,
  lo lee línea por línea y muestra las solicitudes recuperadas (no modifica la base).
