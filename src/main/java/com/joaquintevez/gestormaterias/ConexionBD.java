package com.joaquintevez.gestormaterias;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = leerConfig("DB_URL", "jdbc:postgresql://localhost:5432/gestor_materias");
    private static final String USUARIO = leerConfig("DB_USER", "postgres");
    private static final String CONTRASENA = leerConfig("DB_PASSWORD", "postgres");

    private ConexionBD() {
        // Evita instanciar la clase utilitaria
    }

    private static String leerConfig(String clave, String valorPorDefecto) {
        String valor = System.getenv(clave);
        if (valor == null || valor.isBlank()) {
            return valorPorDefecto;
        }
        return valor.trim();
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }
}
