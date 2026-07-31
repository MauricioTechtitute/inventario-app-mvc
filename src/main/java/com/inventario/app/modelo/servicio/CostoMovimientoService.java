package com.inventario.app.modelo.servicio;

import com.inventario.app.modelo.Movimiento;
import com.inventario.app.modelo.TipoMovimiento;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Calcula el costo de cada movimiento y produce reportes agregados.
 * Temas: Lambda Expressions, Lambda Built-in Functional Interfaces,
 * Collections/Streams/Filters, Terminal Operations: Collectors, Parallel Streams.
 */
public class CostoMovimientoService {

    // Costo fijo por tipo de movimiento, definido con lambdas (CalculadoraCosto).
    private final Map<TipoMovimiento, CalculadoraCosto> costos = new EnumMap<>(TipoMovimiento.class);

    public CostoMovimientoService() {
        costos.put(TipoMovimiento.ENTRADA, cantidad -> 0.0);
        costos.put(TipoMovimiento.SALIDA, cantidad -> Math.max(2000.0, cantidad * 50.0));
    }

    public double calcularCosto(TipoMovimiento tipo, double cantidad) {
        CalculadoraCosto calculadora = costos.get(tipo);
        return calculadora.calcular(cantidad);
    }

    /** Agrupa movimientos por tipo (Collectors.groupingBy). */
    public Map<TipoMovimiento, List<Movimiento>> agruparPorTipo(List<Movimiento> movimientos) {
        return movimientos.stream()
                .collect(Collectors.groupingBy(Movimiento::getTipo));
    }

    /** Suma el total de costos cobrados (Collectors.summingDouble). */
    public double totalCostosCobrados(List<Movimiento> movimientos) {
        return movimientos.stream()
                .collect(Collectors.summingDouble(Movimiento::getCosto));
    }

    /** Suma el total de cantidades usando Function como transformador. */
    public double totalCantidades(List<Movimiento> movimientos, Function<Movimiento, Double> extractor) {
        return movimientos.stream()
                .mapToDouble(extractor::apply)
                .sum();
    }

    /**
     * Mismo calculo que totalCantidades pero con parallelStream para volumenes grandes.
     * Tema: Parallel Streams.
     */
    public double totalCantidadesParalelo(List<Movimiento> movimientos) {
        return movimientos.parallelStream()
                .mapToDouble(Movimiento::getCantidad)
                .sum();
    }

    /** Filtra movimientos por encima de una cantidad minima (Predicate + Streams and Filters). */
    public List<Movimiento> filtrarPorCantidadMinima(List<Movimiento> movimientos, double cantidadMinima) {
        return movimientos.stream()
                .filter(m -> m.getCantidad() >= cantidadMinima)
                .sorted((a, b) -> Double.compare(b.getCantidad(), a.getCantidad()))
                .collect(Collectors.toList());
    }
}
