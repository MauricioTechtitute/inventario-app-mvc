package com.inventario.app.modelo.servicio;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Repositorio generico simple en memoria.
 * Tema: Collections and Generics.
 *
 * @param <T> tipo de elemento almacenado
 */
public class Repositorio<T> {

    private final List<T> elementos = new ArrayList<>();

    public void agregar(T elemento) {
        elementos.add(elemento);
    }

    public List<T> listar() {
        return elementos;
    }

    public Optional<T> buscar(Predicate<T> criterio) {
        return elementos.stream().filter(criterio).findFirst();
    }

    public List<T> filtrar(Predicate<T> criterio) {
        return elementos.stream().filter(criterio).toList();
    }

    public int contar() {
        return elementos.size();
    }
}
