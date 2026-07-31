package com.inventario.app.modelo.concurrencia;

import com.inventario.app.modelo.excepciones.StockInsuficienteException;
import com.inventario.app.modelo.Producto;
import com.inventario.app.modelo.TipoMovimiento;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Procesa varias operaciones sobre un producto en paralelo usando un
 * ExecutorService. Los metodos reabastecer/despachar de Producto son
 * synchronized, por lo que el stock queda protegido ante condiciones de carrera.
 * Tema: Concurrency.
 */
public class ProcesadorMovimientos {

    public record Orden(Producto producto, TipoMovimiento tipo, double cantidad) {
    }

    public void procesarEnParalelo(List<Orden> ordenes) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(4);
        try {
            for (Orden orden : ordenes) {
                executor.submit(() -> ejecutar(orden));
            }
        } finally {
            executor.shutdown();
            executor.awaitTermination(10, TimeUnit.SECONDS);
        }
    }

    private void ejecutar(Orden orden) {
        try {
            if (orden.tipo() == TipoMovimiento.ENTRADA) {
                orden.producto().reabastecer(orden.cantidad());
            } else {
                orden.producto().despachar(orden.cantidad());
            }
        } catch (StockInsuficienteException e) {
            System.out.println("Orden rechazada: " + e.getMessage());
        }
    }
}
