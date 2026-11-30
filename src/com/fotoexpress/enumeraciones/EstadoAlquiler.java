package com.fotoexpress.enumeraciones;

/**
 * Representa el estado de un préstamo o alquiler de cámara.
 */
public enum EstadoAlquiler {
    ACTIVO("Activo"),
    FINALIZADO("Finalizado");

    private final String descripcion;

    EstadoAlquiler(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
