package com.joaquintevez.gestormaterias;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ActividadDAO {

    public Actividad crear(Actividad actividad) throws SQLException {
        if (actividad.getMateria() == null || actividad.getMateria().getId() <= 0) {
            throw new IllegalArgumentException("La actividad debe tener una Materia persistida con ID válido.");
        }

        String sql = """
                INSERT INTO actividad (materia_id, titulo, tipo, fecha_entrega, estado, descripcion)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, actividad.getMateria().getId());
            ps.setString(2, actividad.getTitulo());
            ps.setString(3, actividad.getTipo().getValorBD());

            LocalDate fecha = actividad.getFechaEntrega();
            ps.setDate(4, fecha != null ? Date.valueOf(fecha) : null);

            EstadoActividad estado = actividad.getEstado() != null ? actividad.getEstado() : EstadoActividad.PENDIENTE;
            ps.setString(5, estado.getValorBD());
            ps.setString(6, actividad.getDescripcion());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    actividad.setId(rs.getInt("id"));
                }
            }
        }
        return actividad;
    }

    public List<Actividad> listarTodas() throws SQLException {
        String sql = """
                SELECT a.id, a.titulo, a.tipo, a.fecha_entrega, a.estado, a.descripcion,
                       m.id AS materia_id, m.nombre AS materia_nombre, m.cuatrimestre AS materia_cuatrimestre
                FROM actividad a
                JOIN materia m ON a.materia_id = m.id
                ORDER BY a.fecha_entrega NULLS LAST, a.id
                """;

        List<Actividad> actividades = new ArrayList<>();

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Materia materia = new Materia(
                        rs.getInt("materia_id"),
                        rs.getString("materia_nombre"),
                        rs.getString("materia_cuatrimestre")
                );

                Date fechaSql = rs.getDate("fecha_entrega");
                LocalDate fechaEntrega = fechaSql != null ? fechaSql.toLocalDate() : null;

                Actividad actividad = new Actividad(
                        rs.getInt("id"),
                        materia,
                        rs.getString("titulo"),
                        TipoActividad.desdeValorBD(rs.getString("tipo")),
                        fechaEntrega,
                        EstadoActividad.desdeValorBD(rs.getString("estado")),
                        rs.getString("descripcion")
                );
                actividades.add(actividad);
            }
        }
        return actividades;
    }

    public boolean actualizarEstado(int actividadId, EstadoActividad nuevoEstado) throws SQLException {
        String sql = "UPDATE actividad SET estado = ? WHERE id = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado.getValorBD());
            ps.setInt(2, actividadId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM actividad WHERE id = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}

