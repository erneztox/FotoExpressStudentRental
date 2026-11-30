package com.fotoexpress.modelo;

/**
 * Representa una tienda de servicio técnico asignada a una marca.
 * Almacena el nombre de la tienda y su dirección física.
 */
public class TiendaServicioTecnico {
    private String nombre;
    private String direccion;

    public TiendaServicioTecnico(String nombre, String direccion) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la tienda no puede estar vacío.");
        }
        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("La dirección de la tienda no puede estar vacía.");
        }
        this.nombre = nombre.trim();
        this.direccion = direccion.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("La dirección no puede estar vacía.");
        }
        this.direccion = direccion.trim();
    }

    @Override
    public String toString() {
        return nombre + " (Dirección: " + direccion + ")";
    }
}
