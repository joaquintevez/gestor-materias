package com.joaquintevez.gestormaterias;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        MateriaDAO materiaDAO = new MateriaDAO();
        ActividadDAO actividadDAO = new ActividadDAO();

        try {
            Materia materia = obtenerOCrearMateria(materiaDAO, "Programación II", "2do Cuatrimestre");

            Actividad actividad = new Actividad(
                    materia,
                    "TP Integrador DAO",
                    TipoActividad.TP,
                    LocalDate.of(2026, 12, 10),
                    "Gestión de actividades académicas con Java 21, JDBC y PostgreSQL"
            );

            actividadDAO.crear(actividad);
            actividadDAO.actualizarEstado(actividad.getId(), EstadoActividad.EN_PROGRESO);

            imprimirActividades(actividadDAO.listarTodas());

        } catch (SQLException e) {
            System.err.println("Error al operar con la base de datos: " + e.getMessage());
        }
    }

    private static Materia obtenerOCrearMateria(MateriaDAO materiaDAO, String nombre, String cuatrimestre)
            throws SQLException {
        List<Materia> materias = materiaDAO.listarTodas();
        for (Materia m : materias) {
            if (m.getNombre().equalsIgnoreCase(nombre)) {
                return m;
            }
        }
        return materiaDAO.crear(new Materia(nombre, cuatrimestre));
    }

    private static void imprimirActividades(List<Actividad> actividades) {
        System.out.println("=== Actividades registradas ===");
        if (actividades.isEmpty()) {
            System.out.println("No hay actividades cargadas.");
            return;
        }
        for (Actividad act : actividades) {
            System.out.println(act);
        }
    }
}

