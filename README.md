# Gestor de Alquileres

Sistema de escritorio desarrollado en Java para administrar alquileres inmobiliarios. Permite gestionar propietarios, inquilinos, propiedades, contratos y pagos, además de consultar reportes generales sobre recaudación, deuda y estado de propiedades.

Proyecto realizado para la materia **Programación II** de la **Universidad Nacional de Villa Mercedes (UNViMe)**, carrera **Programador Universitario de Sistemas**.

## Funcionalidades principales

- Inicio de sesión con usuario y contraseña encriptada con BCrypt.
- ABM de propietarios, inquilinos, propiedades, contratos y pagos.
- Búsquedas por criterios relevantes en cada módulo.
- Registro de contratos asociados a una propiedad y un inquilino.
- Control de pagos mensuales con estado `Pagado` o `Pendiente`.
- Panel de reportes con totales, deuda pendiente y pagos por contrato.
- Exportación de reportes ejecutivos en múltiples formatos (**`.pdf`**, **`.html`**, **`.csv`** para Excel y **`.txt`**).

## Tecnologías utilizadas

- **Java 17+** (Swing + JDBC)
- **Apache Maven** (con Maven Wrapper incluido: `mvnw` / `mvnw.cmd`)
- **MySQL** (`mysql-connector-j`)
- **jBCrypt** (seguridad de contraseñas)
- **OpenPDF** (generación de reportes ejecutivos en PDF)
- **JUnit Jupiter 6**, **Mockito 5** y **H2 Database** (pruebas unitarias y de integración)
- **JaCoCo** (análisis y reporte de cobertura de código)

## Estructura del proyecto (Maven)

```text
GestorAlquileres/
|-- .mvn/wrapper/
|-- db/
|   `-- proyecto_abm.sql
|-- src/
|   |-- main/
|   |   |-- java/
|   |   |   |-- controller/
|   |   |   |-- model/
|   |   |   |-- repository/
|   |   |   |-- view/
|   |   |   `-- Main.java
|   |   `-- resources/
|   |       `-- assets/
|   `-- test/
|       `-- java/
|           |-- controller/
|           |-- model/
|           `-- repository/
|-- mvnw
|-- mvnw.cmd
`-- pom.xml
```

## Requisitos previos

Antes de ejecutar el sistema, instalar:

- **JDK 17 o superior**.
- **MySQL Server** (y opcionalmente MySQL Workbench).
- No es obligatorio tener Maven instalado globalmente, ya que el proyecto incluye **Maven Wrapper** (`mvnw` / `mvnw.cmd`).

## Configuración de la base de datos

El proyecto usa una base de datos local llamada `proyecto_abm`. Los datos de conexión por defecto se encuentran en `src/main/java/repository/Conexion.java`:

```java
private static final String DEFAULT_URL  = "jdbc:mysql://localhost:3306/proyecto_abm";
private static final String DEFAULT_USER = "root";
private static final String DEFAULT_PASS = "root123";
```

Si tu usuario o contraseña de MySQL son distintos, modificá esos valores antes de ejecutar la aplicación.

### Crear la base de datos

Desde MySQL Workbench abriendo y ejecutando `db/proyecto_abm.sql`, o desde terminal en la raíz del proyecto:

```bash
mysql -u root -p < db/proyecto_abm.sql
```

### Usuario de prueba

```text
Usuario: admin
Contraseña: admin123
Rol: ADMIN
```

## Compilación y ejecución

### Desde un IDE (IntelliJ IDEA, Eclipse, NetBeans, VS Code)

1. Abrir la carpeta raíz del proyecto como **Proyecto Maven** (el IDE detectará automáticamente `pom.xml` y descargará las dependencias).
2. Asegurarse de que MySQL esté iniciado con la base `proyecto_abm` creada.
3. Ejecutar la clase `src/main/java/Main.java`.

### Desde terminal (Linux / macOS)

Compilar y empaquetar JAR ejecutable con todas las dependencias incluidas:

```bash
./mvnw clean package
```

Ejecutar la aplicación:

```bash
java -jar target/gestor-alquileres-1.0.0.jar
```

### Desde terminal (Windows PowerShell / CMD)

Compilar y empaquetar:

```powershell
.\mvnw.cmd clean package
```

Ejecutar la aplicación:

```powershell
java -jar target/gestor-alquileres-1.0.0.jar
```

> Si querés compilar el JAR omitiendo la ejecución de pruebas: `./mvnw clean package -DskipTests`.

## Pruebas automatizadas y cobertura de código (JaCoCo)

El proyecto cuenta con una suite completa de pruebas en `src/test/java`:

- **`model`**: pruebas unitarias de todas las entidades, constructores, getters/setters y formateo de moneda.
- **`repository`**: pruebas de integración de todos los DAOs (`UsuarioDAO`, `PropietarioDAO`, `InquilinoDAO`, `PropiedadDAO`, `ContratoDAO`, `PagoDAO`, `ReportesDAO` y `Conexion`) utilizando una base **H2 en memoria en modo MySQL** inicializada automáticamente con `db/proyecto_abm.sql` (no requiere tener MySQL levantado ni altera datos reales).
- **`controller`**: pruebas unitarias aisladas con **Mockito** para los 6 controladores, cubriendo validaciones, filtros, selección de tablas y manejo de errores.

### Ejecutar los tests y generar cobertura

En Linux / macOS:

```bash
./mvnw clean verify
```

En Windows:

```powershell
.\mvnw.cmd clean verify
```

Al finalizar, **JaCoCo** verifica el umbral mínimo de cobertura (80% sobre capas lógicas y de datos) y genera el reporte interactivo en:

```text
target/site/jacoco/index.html
```

## Arquitectura por capas

- **`model`**: entidades del dominio (`Usuario`, `Propietario`, `Inquilino`, `Propiedad`, `Contrato`, `Pago`).
- **`view`**: pantallas, paneles y componentes personalizados en Java Swing (`src/main/resources/assets` para iconos e imágenes).
- **`controller`**: coordinación de eventos entre las vistas y los repositorios, validaciones y formateo.
- **`repository`**: capa de persistencia mediante patrón DAO y JDBC.
