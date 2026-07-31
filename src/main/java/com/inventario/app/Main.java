package com.inventario.app;

import com.inventario.app.controlador.InventarioController;
import com.inventario.app.i18n.Mensajes;
import com.inventario.app.vista.VistaConsola;

import java.util.Locale;

/**
 * Punto de entrada. Solo arma las tres capas de MVC y arranca el
 * Controlador; no contiene logica propia ni imprime nada directamente.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        Mensajes mensajes = new Mensajes(new Locale("es"));
        VistaConsola vista = new VistaConsola(mensajes);
        InventarioController controlador = new InventarioController(vista, mensajes);

        controlador.ejecutarDemo();
    }
}
