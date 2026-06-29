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

Todas las opciones se acceden desde el menú de la ventana principal (`MenuCapitaLend`).

### Gestión de solicitantes
- **Registrar solicitante** (opción 1): carga un nuevo solicitante (nombre, DNI, edad, género, situación laboral y familiar) validando los datos antes de persistir en MySQL.
- **Listar solicitantes** (opción 2): muestra todos los solicitantes registrados en la base.
- **Buscar solicitante por nombre** (opción 8): búsqueda lineal implementada en Java, recorriendo la lista en memoria (no usa `WHERE` de SQL).

### Gestión de solicitudes de crédito
- **Registrar solicitud** (opción 3): crea una solicitud asociada a un solicitante existente (monto y observaciones); arranca en estado PENDIENTE.
- **Listar solicitudes** (opción 4): muestra todas las solicitudes registradas, recorriéndolas con un `Iterator` explícito (`hasNext()`/`next()`).
- **Evaluar solicitud** (opción 5): cambia el estado de una solicitud (pendiente, en evaluación, aprobada, rechazada) validando que el estado sea válido.
- **Consultar estado** (opción 6): busca una solicitud por ID y muestra su detalle.
- **Generar reporte** (opción 7): resumen de operaciones con totales por estado, monto total y detalle completo.
- **Ordenar solicitudes por monto** (opción 9): ordenamiento por bubble sort de mayor a menor, implementado en Java (no usa `ORDER BY` ni `Collections.sort`).

### Persistencia en archivos CSV (complementaria a MySQL)
Los archivos CSV **no reemplazan** la base de datos: MySQL sigue siendo la fuente de verdad. El CSV permite exportar y recuperar datos en un archivo portable.
La lógica de I/O está centralizada en `src/util/GestorArchivos.java`
(`BufferedWriter`/`FileWriter` para escribir y `BufferedReader`/`FileReader` para leer), siguiendo el mismo criterio de separación de responsabilidades que los DAO.

- **Exportar solicitudes a CSV** (opción 10): elige la ubicación con `JFileChooser` y guarda todas las solicitudes (con cabecera) en un archivo `.csv`.
- **Importar solicitudes desde CSV** (opción 11): elige un archivo con `JFileChooser`, lo lee línea por línea y muestra las solicitudes recuperadas (no modifica la base).

> Nota: la clase `Asesor` (modelo) está incluida en el diseño de dominio, pero por ahora no tiene opciones de alta/listado en el menú; las solicitudes se asocian a un asesor por defecto.

## Arquitectura
Patrón **MVC** con capas separadas:
- `modelo/` — entidades de dominio (`Persona` abstracta, `Asesor`, `Solicitante`, `Solicitud`).
- `dao/` — acceso a datos (patrón DAO): aísla el SQL de MySQL.
- `db/` — `ConexionDB` (patrón Singleton) gestiona la conexión JDBC.
- `control/` — `GestorSolicitud`: lógica de negocio, validaciones y algoritmos (búsqueda/ordenamiento).
- `util/` — `GestorArchivos`: manejo de archivos (I/O) para los CSV.
- `vista/` — `MenuCapitaLend`: interfaz Swing.
