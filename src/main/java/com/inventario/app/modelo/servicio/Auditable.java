package com.inventario.app.modelo.servicio;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotacion personalizada (Appendix A: Annotations).
 * Marca los metodos cuyas ejecuciones deben quedar registradas para auditoria.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Auditable {
    String motivo() default "operacion sobre producto";
}
