package com.joaquintevez.gestormaterias;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        MateriaDAO materiaDAO = new MateriaDAO();
        ActividadDAO actividadDAO = new ActividadDAO();

        try {
            List<Materia> materiasExistentes = materiaDAO.listarTodas();
            Materia materia;

            if (materiasExistentes.isEmpty()) {
                materia = materiaDAO.crear(new Materia("Programación II", "2do Cuatrimestre"));
                System.out.println("Materia creada: " + materia + " (ID: " + materia.getId() + ")");
            } else {
                materia = materiasExistentes.get(0);
                System.out.println("Usando materia existente: " + materia + " (ID: " + materia.getId() + ")");
            }

            Actividad nuevaActividad = new Actividad(
                    materia,
                    "TP Integrador con DAO",
                    TipoActividad.TP,
                    LocalDate.of(2026, 12, 10),
                    "Persistencia desacoplada con JDBC y PostgreSQL"
            );
            actividadDAO.crear(nuevaActividad);
            System.out.println("Actividad creada con ID: " + nuevaActividad.getId());

            boolean actualizado = actividadDAO.actualizarEstado(nuevaActividad.getId(), EstadoActividad.EN_PROGRESO);
            System.out.println("Estado actualizado a EN_PROGRESO: " + actualizado);

            System.out.println("\n--- Actividades en PostgreSQL ---");
            for (Actividad act : actividadDAO.listarTodas()) {
                System.out.println(act);
            }

        } catch (SQLException e) {
            System.out.println("Error en base de datos: " + e.getMessage());
        }
    }
}

