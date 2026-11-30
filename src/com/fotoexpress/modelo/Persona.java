package com.fotoexpress.modelo;

/**
 * Clase base que representa a una persona en el sistema.
 * Demuestra herencia y encapsulamiento.
 */
public class Persona {
    private String nombre;
    private String rut;

    public Persona(String nombre, String rut) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la persona no puede estar vacío.");
        }
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT de la persona no puede estar vacío.");
        }
        this.nombre = nombre.trim();
        this.rut = rut.trim();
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

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        this.rut = rut.trim();
    }

    @Override
    public String toString() {
        return nombre + " (RUT: " + rut + ")";
    }
}
