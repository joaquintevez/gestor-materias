package com.joaquintevez.gestormaterias;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Materia materia = new Materia("Programación II", "2do Cuatrimestre");
        Actividad actividad = new Actividad(
                materia,
                "TP Integrador JDBC",
                TipoActividad.values()[0],
                LocalDate.of(2026, 12, 10),
                "Probar modelo y conexión a PostgreSQL"
        );

        System.out.println("Materia: " + materia);
        System.out.println("Actividad: " + actividad);
        System.out.println("Estado inicial: " + actividad.getEstado());

        try (Connection con = ConexionBD.obtenerConexion()) {
            System.out.println("Conectado a: " + con.getCatalog());
        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}
