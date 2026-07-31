package com.inventario.app.modelo.persistencia;

import com.inventario.app.modelo.TipoMovimiento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Acceso a datos de la tabla costos_movimiento, que permite configurar
 * en base de datos el costo fijo/minimo por tipo de movimiento.
 */
public class CostoMovimientoDAO {

    public double obtenerCosto(TipoMovimiento tipo) throws SQLException {
        String sql = "SELECT valor FROM costos_movimiento WHERE tipo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipo.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("valor") : 0.0;
            }
        }
    }

    public boolean actualizarCosto(TipoMovimiento tipo, double nuevoValor) throws SQLException {
        String sql = "UPDATE costos_movimiento SET valor = ? WHERE tipo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, nuevoValor);
            ps.setString(2, tipo.name());
            return ps.executeUpdate() > 0;
        }
    }
}
