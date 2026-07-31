package com.inventario.app.modelo.persistencia;

import com.inventario.app.modelo.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla items_catalogo (perecederos, lotes,
 * promociones), usando una columna discriminadora "tipo".
 */
public class ItemCatalogoDAO {

    public void crear(ItemCatalogo item) throws SQLException {
        String sql = "INSERT INTO items_catalogo (nombre, codigo_producto, tipo, valor_principal, tasa, dias_plazo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getNombre());
            ps.setString(2, item.getCodigoProductoAsociado());
            ps.setString(3, item.getTipoItem());

            if (item instanceof ItemPerecedero perecedero) {
                ps.setDouble(4, perecedero.calcularCostoMensual());
                ps.setNull(5, Types.DOUBLE);
                ps.setInt(6, perecedero.getDiasVidaUtil());
            } else if (item instanceof ItemLote lote) {
                ps.setDouble(4, lote.getValorLote());
                ps.setDouble(5, lote.calcularCostoMensual() / lote.getValorLote());
                ps.setInt(6, lote.getDiasVencimiento());
            } else if (item instanceof ItemPromocion promocion) {
                ps.setDouble(4, promocion.getPresupuesto());
                ps.setDouble(5, promocion.calcularCostoMensual() / promocion.getPresupuesto());
                ps.setInt(6, promocion.getDuracionMeses() * 30);
            } else {
                ps.setNull(4, Types.DOUBLE);
                ps.setNull(5, Types.DOUBLE);
                ps.setNull(6, Types.INTEGER);
            }
            ps.executeUpdate();
        }
    }

    public List<ItemCatalogo> listarPorProducto(String codigoProducto) throws SQLException {
        String sql = "SELECT id, nombre, codigo_producto, tipo, valor_principal, tasa, dias_plazo "
                + "FROM items_catalogo WHERE codigo_producto = ?";
        List<ItemCatalogo> resultado = new ArrayList<>();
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

    private ItemCatalogo mapear(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nombre = rs.getString("nombre");
        String codigoProducto = rs.getString("codigo_producto");
        String tipo = rs.getString("tipo");
        double valorPrincipal = rs.getDouble("valor_principal");
        double tasa = rs.getDouble("tasa");
        int dias = rs.getInt("dias_plazo");

        return switch (tipo) {
            case "Perecedero" -> new ItemPerecedero(id, nombre, codigoProducto, valorPrincipal, dias);
            case "Lote" -> new ItemLote(id, nombre, codigoProducto, valorPrincipal, tasa, dias);
            case "Promocion" -> new ItemPromocion(id, nombre, codigoProducto, valorPrincipal, tasa, Math.max(1, dias / 30));
            default -> throw new IllegalStateException("Tipo de item desconocido: " + tipo);
        };
    }
}
