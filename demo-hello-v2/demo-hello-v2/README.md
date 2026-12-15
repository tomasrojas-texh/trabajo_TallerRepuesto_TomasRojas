# Taller mecánico - Gestión de repuestos

Aplicación de escritorio (JavaFX) con base de datos Oracle para administrar el inventario de repuestos de un taller mecánico.

## Contexto de negocio

Un taller vende repuestos para autos y necesita saber qué tiene en stock, a qué precio y para qué vehículos sirve cada pieza. La aplicación permite registrar, consultar, modificar y eliminar repuestos. Hay tres tipos:

| Tipo | Atributos propios |
|---|---|
| **Filtro** | Es reutilizable, tipo de filtro (Aceite, Aire, Combustible) |
| **Neumático** | Es radial, rodado (Aro 14, Aro 15, Aro 16) |
| **Batería** | Marca, es sellada, voltaje (V), capacidad (Ah) |

Todos comparten: ID, es original, descripción, año del modelo compatible y precio.

La tabla muestra además la columna **Compatibilidad**, que se calcula (no se guarda en la base de datos): si el año del modelo compatible es anterior a 2010 muestra "Vehículo Antiguo"; en otro caso, "Vehículo Moderno".

## Funcionalidades

- Crear, actualizar, eliminar y listar repuestos (CRUD completo).
- Al hacer click en una fila de la tabla, sus datos se cargan en el formulario y se activan los botones Actualizar y Eliminar. Ambos piden confirmación.
- **Buscar por ID**: consulta el registro y muestra sus datos en una ventana de aviso (Alert).
- **Filtro de la tabla**: un cuadro de texto filtra en vivo por ID, tipo, descripción, detalle o compatibilidad.
- Validación en el formulario (los campos inválidos se marcan en rojo y se explica el motivo) y también en los setters del modelo.

## Arquitectura (MVC)

```
com.example.demo
├── HelloApplication      Clase principal JavaFX (por defecto, sin modificar)
├── Launcher              Punto de entrada alternativo (por defecto, sin modificar)
├── HelloController       Controller: conecta la vista con el repositorio
├── model/                Repuesto (abstracta), Filtro, Neumatico, Bateria
├── repository/           RepuestoRepository (interfaz) + RepuestoRepositoryImpl
├── dao/                  RepuestoDAO (interfaz) + RepuestoDAOImpl (JDBC)
├── db/                   ConexionDB (conexión a Oracle)
└── exception/            RepuestoException (excepción propia)
resources/com/example/demo/
├── hello-view.fxml       Vista principal
└── style.css             Estilos (campos con error, mensajes)
sql/
├── script.sql            Crea usuario y tabla desde cero
└── migracion_bateria.sql Actualiza una tabla existente (agrega Bateria)
```

Flujo de una operación: **Controller → Repository → DAO → Oracle DB**. Todas las subclases se guardan en una única tabla `REPUESTO`, con la columna `TIPO` como discriminador.

## Requisitos

- JDK 21
- Maven 3.9 o superior
- Docker Desktop (para levantar Oracle)
- Conexión a internet la primera vez (Maven descarga JavaFX y el driver `ojdbc11`)

## Base de datos

Se usa Oracle Database 21c Express Edition en un contenedor Docker llamado `oracle-xe`.

Valores que usa este proyecto (ajústalos si tu `docker-compose.yml` define otros):

| Dato | Valor |
|---|---|
| Contenedor | `oracle-xe` |
| Puerto | `1521` |
| Servicio | `XEPDB1` |
| Clave de `sys` | `admin123` |
| Usuario de la aplicación | `taller` / `taller123` |

1. Levantar Oracle (desde la carpeta del proyecto):
   ```powershell
   docker compose up -d
   docker logs -f oracle-xe
   ```
   Espera el mensaje `DATABASE IS READY TO USE!` y sal con `Ctrl + C`.

2. Crear el usuario y la tabla (instalación nueva):
   ```powershell
   docker cp sql/script.sql oracle-xe:/tmp/script.sql
   docker exec -it oracle-xe sqlplus "sys/admin123@//localhost:1521/XEPDB1 as sysdba" "@/tmp/script.sql"
   ```
   Si el usuario `taller` ya existe, el error `ORA-01920` se puede ignorar.

3. Si ya tenías la tabla `REPUESTO` de una versión anterior (sin Batería), en vez del paso 2 ejecuta la migración. Conserva los datos:
   ```powershell
   docker cp sql/migracion_bateria.sql oracle-xe:/tmp/migracion_bateria.sql
   docker exec -it oracle-xe sqlplus "sys/admin123@//localhost:1521/XEPDB1 as sysdba" "@/tmp/migracion_bateria.sql"
   ```

Las comillas en los comandos son necesarias en PowerShell, porque el `@` tiene un significado especial.

## Configuración de la conexión

Está en `src/main/java/com/example/demo/db/ConexionDB.java`:

```java
private static final String URL = "jdbc:oracle:thin:@//localhost:1521/XEPDB1";
private static final String USUARIO = "taller";
private static final String CLAVE = "taller123";
```

Si tu servicio no se llama `XEPDB1` (por ejemplo `FREEPDB1` con la imagen Oracle Free), cambia la URL.

## Ejecución

Desde la terminal, en la carpeta del proyecto:

```
mvn clean javafx:run
```

O desde IntelliJ: ejecutar la clase `Launcher` (o `RepuestoApplication`).

Si Maven o IntelliJ usan otro JDK, configura el 21 en `File > Project Structure > Project > SDK` y en `Settings > Build Tools > Maven > Runner > JRE`.

## Mejoras implementadas

1. **Nueva subclase `Bateria`** (hereda de `Repuesto`) con atributos String (marca), Boolean (es sellada), Integer (voltaje) y Double (capacidad). Se valida en los setters del modelo y en el controller; los campos con error se resaltan en rojo y aparece un mensaje con el motivo.
2. **Búsqueda por ID** con un botón que recorre Controller → Repository → DAO → Oracle y muestra el detalle en un Alert.
3. **Ventana y documentación**: tamaño y título descriptivo de la ventana, y este README.
4. **Mejora libre: filtro en vivo sobre la tabla** (`FilteredList` + `SortedList`, que además mantiene el orden por columnas).
