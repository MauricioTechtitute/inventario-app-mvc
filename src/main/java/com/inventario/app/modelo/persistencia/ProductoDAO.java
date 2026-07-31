package com.inventario.app.modelo.persistencia;

import com.inventario.app.modelo.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de la tabla productos. */
public class ProductoDAO {

    public void crear(int idAlmacen, Producto producto) throws SQLException {
        String sql = "INSERT INTO productos (codigo_producto, nombre, stock, id_almacen) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setDouble(3, producto.getStock());
            ps.setInt(4, idAlmacen);
            ps.executeUpdate();
        }
    }

    public List<Producto> listarPorAlmacen(int idAlmacen) throws SQLException {
        String sql = "SELECT codigo_producto, nombre, stock FROM productos WHERE id_almacen = ?";
        List<Producto> resultado = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idAlmacen);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new Producto(rs.getString("codigo_producto"), rs.getString("nombre"), rs.getDouble("stock")));
                }
            }
        }
        return resultado;
    }

    public boolean actualizarStock(String codigoProducto, double nuevoStock) throws SQLException {
        String sql = "UPDATE productos SET stock = ? WHERE codigo_producto = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, nuevoStock);
            ps.setString(2, codigoProducto);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String codigoProducto) throws SQLException {
        String sql = "DELETE FROM productos WHERE codigo_producto = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoProducto);
            return ps.executeUpdate() > 0;
        }
    }
}
