package com.inventario.app.modelo.persistencia;

import com.inventario.app.modelo.Movimiento;
import com.inventario.app.modelo.TipoMovimiento;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de la tabla movimientos. */
public class MovimientoDAO {

    public void crear(Movimiento movimiento) throws SQLException {
        String sql = "INSERT INTO movimientos (codigo_producto, tipo, cantidad, costo, fecha) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, movimiento.getCodigoProducto());
            ps.setString(2, movimiento.getTipo().name());
            ps.setDouble(3, movimiento.getCantidad());
            ps.setDouble(4, movimiento.getCosto());
            ps.setTimestamp(5, Timestamp.valueOf(movimiento.getFecha()));
            ps.executeUpdate();
        }
    }

    public List<Movimiento> listarPorProducto(String codigoProducto) throws SQLException {
        String sql = "SELECT id, codigo_producto, tipo, cantidad, costo, fecha FROM movimientos "
                + "WHERE codigo_producto = ? ORDER BY fecha";
        List<Movimiento> resultado = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoProducto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(mapear(rs));
                }
            }
        }
        return resultado;
    }

    private Movimiento mapear(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String codigoProducto = rs.getString("codigo_producto");
        TipoMovimiento tipo = TipoMovimiento.valueOf(rs.getString("tipo"));
        double cantidad = rs.getDouble("cantidad");
        double costo = rs.getDouble("costo");
        // La fecha real queda en la BD; el objeto Movimiento usa la fecha de creacion
        // porque su constructor la fija automaticamente (simplificacion didactica).
        LocalDateTime fechaBD = rs.getTimestamp("fecha").toLocalDateTime();
        Movimiento m = new Movimiento(id, codigoProducto, tipo, cantidad, costo);
        m.setNotaTemporal("fecha_bd=" + fechaBD);
        return m;
    }
}
