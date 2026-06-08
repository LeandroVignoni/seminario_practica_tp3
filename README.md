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
