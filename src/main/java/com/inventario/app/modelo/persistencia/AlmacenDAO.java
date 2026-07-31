package com.inventario.app.modelo.persistencia;

import com.inventario.app.modelo.Almacen;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla almacenes.
 * Todas las consultas usan PreparedStatement para evitar inyeccion SQL
 * (tema: Secure Coding Guidelines / Appendix B - Security).
 */
public class AlmacenDAO {

    public int crear(Almacen almacen) throws SQLException {
        String sql = "INSERT INTO almacenes (nombre) VALUES (?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, almacen.getNombre());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public List<Almacen> listarTodos() throws SQLException {
        String sql = "SELECT id, nombre FROM almacenes ORDER BY id";
        List<Almacen> resultado = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new Almacen(rs.getInt("id"), rs.getString("nombre")));
            }
        }
        return resultado;
    }

    public boolean actualizar(int id, String nuevoNombre) throws SQLException {
        String sql = "UPDATE almacenes SET nombre = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoNombre);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM almacenes WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
