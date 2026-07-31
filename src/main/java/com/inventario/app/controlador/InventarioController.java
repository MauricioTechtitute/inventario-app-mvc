package com.inventario.app.controlador;

import com.inventario.app.i18n.Mensajes;
import com.inventario.app.modelo.*;
import com.inventario.app.modelo.concurrencia.ProcesadorMovimientos;
import com.inventario.app.modelo.excepciones.StockInsuficienteException;
import com.inventario.app.modelo.io.RespaldoIO;
import com.inventario.app.modelo.persistencia.*;
import com.inventario.app.modelo.servicio.AuditorReflexion;
import com.inventario.app.modelo.servicio.CostoMovimientoService;
import com.inventario.app.modelo.servicio.Repositorio;
import com.inventario.app.vista.VistaConsola;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Capa de Controlador (MVC): coordina el Modelo (entidades, servicios,
 * persistencia) y la Vista (consola), sin imprimir nada por su cuenta
 * y sin decidir reglas de negocio (esas viven en el Modelo).
 */
public class InventarioController {

    private final VistaConsola vista;
    private final Mensajes mensajes;

    private final Almacen almacen = new Almacen(1, "Almacen Central");
    private final Repositorio<Movimiento> repoMovimientos = new Repositorio<>();
    private final CostoMovimientoService costos = new CostoMovimientoService();
    private final AuditorReflexion auditor = new AuditorReflexion();
    private final RespaldoIO respaldoIO = new RespaldoIO();
    private final ProcesadorMovimientos procesador = new ProcesadorMovimientos();

    private int consecutivoMovimiento = 1;

    public InventarioController(VistaConsola vista, Mensajes mensajes) {
        this.vista = vista;
        this.mensajes = mensajes;
    }

    /** Ejecuta el flujo completo de la demo, tema por tema. */
    public void ejecutarDemo() throws InterruptedException {
        vista.mostrarTitulo();

        mostrarMetodosAuditables();

        Producto producto1 = new Producto("P-001", "Teclado Mecanico", 100);
        Producto producto2 = new Producto("P-002", "Mouse Inalambrico", 50);
        almacen.agregarProducto(producto1);
        almacen.agregarProducto(producto2);

        registrarMovimientosDeEjemplo(producto1, producto2);
        vista.mostrarStock(producto1.getCodigo(), producto1.getStock());

        List<ItemCatalogo> items = crearItemsDeEjemplo(producto1, producto2);
        items.forEach(vista::mostrarItemCreado);

        mostrarReportes();
        mostrarCustomStream();
        procesarConcurrencia(producto1);
        generarRespaldoIO(producto1);
        persistirEnBaseDeDatos(producto1, producto2, items);
    }

    private void mostrarMetodosAuditables() {
        vista.mostrarMetodosAuditables("Producto", auditor.listarMetodosAuditables(Producto.class));
    }

    private void registrarMovimientosDeEjemplo(Producto producto1, Producto producto2) {
        try {
            registrar(producto1, TipoMovimiento.ENTRADA, 30);
            registrar(producto1, TipoMovimiento.SALIDA, 20);
            registrar(producto2, TipoMovimiento.SALIDA, 500); // fuerza excepcion a proposito
        } catch (StockInsuficienteException e) {
            vista.mostrarMovimientoFallido(e.getMessage());
        }
    }

    private void registrar(Producto producto, TipoMovimiento tipo, double cantidad) throws StockInsuficienteException {
        double costo = costos.calcularCosto(tipo, cantidad);
        if (tipo == TipoMovimiento.ENTRADA) {
            producto.reabastecerConValidacion(cantidad);
        } else {
            producto.despacharConValidacion(cantidad);
        }
        Movimiento m = new Movimiento(consecutivoMovimiento++, producto.getCodigo(), tipo, cantidad, costo);
        producto.registrarMovimiento(m);
        repoMovimientos.agregar(m);
    }

    private List<ItemCatalogo> crearItemsDeEjemplo(Producto producto1, Producto producto2) {
        return List.of(
                new ItemPerecedero(1, "Empaque Refrigerado", producto1.getCodigo(), 8000, 15),
                new ItemLote(2, "Lote Importacion 2026-Q1", producto1.getCodigo(), 2_000_000, 0.008, 90),
                new ItemPromocion(3, "Promocion Lanzamiento", producto2.getCodigo(), 3_000_000, 0.015, 12)
        );
    }

    private void mostrarReportes() {
        List<Movimiento> movimientos = repoMovimientos.listar();
        Map<TipoMovimiento, List<Movimiento>> porTipo = costos.agruparPorTipo(movimientos);
        vista.mostrarAgrupacionPorTipo(porTipo);
        vista.mostrarTotalCostos(costos.totalCostosCobrados(movimientos));
        vista.mostrarTotalCantidadesParalelo(costos.totalCantidadesParalelo(movimientos));
    }

    private void mostrarCustomStream() {
        long totalProductos = almacen.streamProductos().count();
        vista.mostrarCantidadProductos(totalProductos);
    }

    private void procesarConcurrencia(Producto producto1) throws InterruptedException {
        procesador.procesarEnParalelo(List.of(
                new ProcesadorMovimientos.Orden(producto1, TipoMovimiento.ENTRADA, 10),
                new ProcesadorMovimientos.Orden(producto1, TipoMovimiento.ENTRADA, 20),
                new ProcesadorMovimientos.Orden(producto1, TipoMovimiento.SALIDA, 5)
        ));
        vista.mostrarStockTrasConcurrencia(producto1.getStock());
    }

    private void generarRespaldoIO(Producto producto1) {
        try {
            respaldoIO.generarExtractoTexto(producto1.getCodigo(), repoMovimientos.listar(),
                    Path.of("extracto_" + producto1.getCodigo() + ".txt"));
            respaldoIO.serializarMovimientos(repoMovimientos.listar(), new File("respaldo_movimientos.dat"));
            vista.mostrarRespaldoGenerado();
        } catch (IOException e) {
            vista.mostrarErrorIO(e.getMessage());
        }
    }

    private void persistirEnBaseDeDatos(Producto producto1, Producto producto2, List<ItemCatalogo> items) {
        AlmacenDAO almacenDAO = new AlmacenDAO();
        ProductoDAO productoDAO = new ProductoDAO();
        MovimientoDAO movimientoDAO = new MovimientoDAO();
        ItemCatalogoDAO itemDAO = new ItemCatalogoDAO();
        try {
            int idAlmacen = almacenDAO.crear(almacen);
            productoDAO.crear(idAlmacen, producto1);
            productoDAO.crear(idAlmacen, producto2);
            for (Movimiento m : repoMovimientos.listar()) {
                movimientoDAO.crear(m);
            }
            for (ItemCatalogo item : items) {
                itemDAO.crear(item);
            }
            vista.mostrarPersistenciaExitosa();
        } catch (SQLException e) {
            // Si XAMPP/MySQL no esta disponible, la app sigue funcionando;
            // solo se informa el error de forma localizada a traves de la Vista.
            vista.mostrarErrorConexion(e.getMessage());
        }
    }
}
