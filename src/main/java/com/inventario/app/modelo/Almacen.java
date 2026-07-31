package com.inventario.app.modelo;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Entidad Almacen: agrupa productos. Implementa Iterable para poder recorrerse
 * con for-each, y expone un Stream construido con un Spliterator propio
 * (tema: Creating Custom Streams).
 */
public class Almacen implements Iterable<Producto> {

    private final int id;
    private final String nombre;
    private final List<Producto> productos = new ArrayList<>();

    public Almacen(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public void agregarProducto(Producto producto) {
        productos.add(producto);
    }

    @Override
    public Iterator<Producto> iterator() {
        return productos.iterator();
    }

    /** Stream construido a partir de un Spliterator personalizado (Custom Streams). */
    public Stream<Producto> streamProductos() {
        Spliterator<Producto> spliterator = new ProductoSpliterator(productos, 0, productos.size());
        return StreamSupport.stream(spliterator, false);
    }

    /**
     * Spliterator personalizado que particiona la lista de productos por mitades.
     * Version minima con fines didacticos del tema Custom Spliterator.
     */
    private static class ProductoSpliterator implements Spliterator<Producto> {
        private final List<Producto> origen;
        private int inicio;
        private final int fin;

        ProductoSpliterator(List<Producto> origen, int inicio, int fin) {
            this.origen = origen;
            this.inicio = inicio;
            this.fin = fin;
        }

        @Override
        public boolean tryAdvance(java.util.function.Consumer<? super Producto> action) {
            if (inicio < fin) {
                action.accept(origen.get(inicio));
                inicio++;
                return true;
            }
            return false;
        }

        @Override
        public Spliterator<Producto> trySplit() {
            int restantes = fin - inicio;
            if (restantes < 2) {
                return null;
            }
            int medio = inicio + restantes / 2;
            Spliterator<Producto> mitad = new ProductoSpliterator(origen, inicio, medio);
            this.inicio = medio;
            return mitad;
        }

        @Override
        public long estimateSize() {
            return fin - inicio;
        }

        @Override
        public int characteristics() {
            return ORDERED | SIZED | SUBSIZED | NONNULL;
        }
    }
}
