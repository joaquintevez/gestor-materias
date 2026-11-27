# Gestor de Materias

Aplicación de consola en Java para organizar materias y actividades académicas (TP, exámenes y parciales). Proyecto personal para practicar Programación Orientada a Objetos (POO), patrón DAO, validaciones de entrada y persistencia relacional en PostgreSQL mediante JDBC.

## Estado del proyecto

✅ **Completo (v1.0)**: aplicación funcional de punta a punta con menú interactivo por consola, validaciones de entrada, confirmación ante eliminaciones, capa DAO desacoplada y conexión a PostgreSQL configurada mediante variables de entorno.

## Tecnologías

- **Java 21**
- **Maven**
- **PostgreSQL**
- **JDBC** (`PreparedStatement`, `ResultSet`, `Connection`)

## Funcionalidades

- Crear y listar materias académicas.
- Crear y listar actividades asociadas a una materia (con fecha de entrega opcional).
- Actualizar el estado de una actividad (`Pendiente`, `En progreso`, `Hecho`).
- Eliminar actividades y materias con confirmación previa.
- Validación de entradas por consola y manejo de errores.

## Estructura del proyecto

- `schema.sql`: creación de la base `gestor_materias`, tablas `materia` y `actividad`, claves foráneas y restricciones `CHECK`.
- `src/main/java/com/joaquintevez/gestormaterias/`:
  - `Materia.java` y `Actividad.java`: entidades del dominio.
  - `TipoActividad.java` y `EstadoActividad.java`: enums con mapeo explícito hacia y desde los valores permitidos en PostgreSQL (`TP`, `Examen`, `Parcial` / `Pendiente`, `En progreso`, `Hecho`).
  - `ConexionBD.java`: gestión de conexión a PostgreSQL vía JDBC leyendo variables de entorno (`DB_URL`, `DB_USER`, `DB_PASSWORD`) con valores por defecto para desarrollo local.
  - `MateriaDAO.java` y `ActividadDAO.java`: operaciones CRUD desacopladas de la interfaz de consola.
  - `Main.java`: menú interactivo por consola con validaciones y confirmaciones.

## Base de datos y configuración

El esquema está definido en `schema.sql` e incluye dos tablas principales:

- `materia`: materias cursadas (`id`, `nombre`, `cuatrimestre`).
- `actividad`: TPs, exámenes y parciales asociados a `materia` (`materia_id`), con `CHECK` para `tipo` y `estado`.

1. Crear la base de datos y ejecutar `schema.sql`:

```sql
CREATE DATABASE gestor_materias;
-- Luego ejecutar el contenido de schema.sql en la base gestor_materias
