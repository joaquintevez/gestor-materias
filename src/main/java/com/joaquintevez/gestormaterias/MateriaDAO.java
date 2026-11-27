package com.joaquintevez.gestormaterias;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MateriaDAO {

    public Materia crear(Materia materia) throws SQLException {
        String sql = "INSERT INTO materia (nombre, cuatrimestre) VALUES (?, ?) RETURNING id";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, materia.getNombre());
            ps.setString(2, materia.getCuatrimestre());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    materia.setId(rs.getInt("id"));
                }
            }
        }
        return materia;
    }

    public List<Materia> listarTodas() throws SQLException {
        String sql = "SELECT id, nombre, cuatrimestre FROM materia ORDER BY id";
        List<Materia> materias = new ArrayList<>();

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                materias.add(new Materia(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("cuatrimestre")
                ));
            }
        }
        return materias;
    }

    public Materia buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, cuatrimestre FROM materia WHERE id = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Materia(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("cuatrimestre")
                    );
                }
            }
        }
        return null;
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM materia WHERE id = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}

