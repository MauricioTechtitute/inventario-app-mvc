package com.inventario.app.modelo.io;

import com.inventario.app.modelo.Movimiento;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Operaciones de entrada/salida sobre movimientos.
 * Tema: Java I/O Fundamentals and File I/O (NIO.2), Serialization.
 */
public class RespaldoIO {

    /** Escribe un extracto de texto plano usando NIO.2 (Files.write). */
    public void generarExtractoTexto(String codigoProducto, List<Movimiento> movimientos, Path destino) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("Extracto del producto ").append(codigoProducto).append(System.lineSeparator());
        for (Movimiento m : movimientos) {
            sb.append(m).append(System.lineSeparator());
        }
        Files.writeString(destino, sb.toString(), StandardCharsets.UTF_8);
    }

    /** Lee un archivo de texto plano usando NIO.2. */
    public String leerArchivoTexto(Path origen) throws IOException {
        return Files.readString(origen, StandardCharsets.UTF_8);
    }

    /** Serializa la lista de movimientos a un archivo binario (ObjectOutputStream). */
    public void serializarMovimientos(List<Movimiento> movimientos, File destino) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(destino)))) {
            oos.writeObject(movimientos);
        }
    }

    /** Deserializa la lista de movimientos desde un archivo binario (ObjectInputStream). */
    @SuppressWarnings("unchecked")
    public List<Movimiento> deserializarMovimientos(File origen) throws IOException, ClassNotFoundException {
        if (!origen.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(origen)))) {
            return (List<Movimiento>) ois.readObject();
        }
    }
}
