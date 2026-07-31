package com.inventario.app.modelo.servicio;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Recorre por reflexion los metodos de una clase y devuelve cuales estan
 * marcados con la anotacion personalizada @Auditable.
 * Tema: Appendix A - Annotations (uso en tiempo de ejecucion con reflexion).
 *
 * Nota de diseno MVC: esta clase pertenece al Modelo, por lo que NO imprime
 * nada por consola; solo calcula y devuelve datos. Quien los muestra es la Vista.
 */
public class AuditorReflexion {

    public record MetodoAuditable(String nombre, String motivo) {
    }

    public List<MetodoAuditable> listarMetodosAuditables(Class<?> clase) {
        List<MetodoAuditable> resultado = new ArrayList<>();
        for (Method metodo : clase.getDeclaredMethods()) {
            if (metodo.isAnnotationPresent(Auditable.class)) {
                Auditable info = metodo.getAnnotation(Auditable.class);
                resultado.add(new MetodoAuditable(metodo.getName(), info.motivo()));
            }
        }
        return resultado;
    }
}
