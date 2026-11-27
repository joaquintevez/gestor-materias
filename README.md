# Gestor de Materias

Aplicación en Java para organizar materias y actividades académicas (TP, exámenes y parciales). Proyecto personal para practicar Programación Orientada a Objetos (POO), patrón DAO y persistencia relacional en PostgreSQL mediante JDBC.

## Estado del proyecto

✅ **Funcional (núcleo DAO y persistencia E2E)**: ya cuenta con el esquema de base de datos, conexión JDBC a PostgreSQL, modelos de dominio, enums mapeados a las restricciones `CHECK` de la BD y clases DAO (`MateriaDAO` y `ActividadDAO`) probadas desde `Main`.

## Tecnologías

- **Java 21**
- **Maven**
- **PostgreSQL**
- **JDBC** (`PreparedStatement`, `ResultSet`, `Connection`)

## Estructura del proyecto

- `schema.sql`: creación de la base `gestor_materias`, tablas `materia` y `actividad`, claves foráneas y restricciones `CHECK`.
- `src/main/java/com/joaquintevez/gestormaterias/`:
  - `Materia.java` y `Actividad.java`: entidades del dominio.
  - `TipoActividad.java` y `EstadoActividad.java`: enums con mapeo explícito hacia y desde los valores permitidos en PostgreSQL (`TP`, `Examen`, `Parcial` / `Pendiente`, `En progreso`, `Hecho`).
  - `ConexionBD.java`: gestión de conexión a PostgreSQL vía JDBC.
  - `MateriaDAO.java` y `ActividadDAO.java`: operaciones de acceso a datos desacopladas de `Main`.
  - `Main.java`: punto de entrada para probar el ciclo de creación, actualización y consulta de datos.

## Base de datos

El esquema está definido en `schema.sql` e incluye dos tablas principales:

- `materia`: materias cursadas (`id`, `nombre`, `cuatrimestre`).
- `actividad`: TPs, exámenes y parciales asociados a `materia` (`materia_id`), con `CHECK` para `tipo` y `estado`.

Para levantar la base:

```sql
CREATE DATABASE gestor_materias;
-- Luego ejecutar el contenido de schema.sql en la base gestor_materias
