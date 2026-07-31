package com.inventario.app.i18n;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Acceso centralizado a los textos de la aplicacion segun el Locale activo.
 * Tema: Localization (Locale, ResourceBundle, Properties).
 */
public class Mensajes {

    private ResourceBundle bundle;
    private Locale locale;

    public Mensajes(Locale locale) {
        cambiarLocale(locale);
    }

    public void cambiarLocale(Locale locale) {
        this.locale = locale;
        this.bundle = ResourceBundle.getBundle("mensajes", locale);
    }

    public String get(String clave) {
        return bundle.getString(clave);
    }

    public String get(String clave, Object... argumentos) {
        return String.format(locale, bundle.getString(clave), argumentos);
    }
}
