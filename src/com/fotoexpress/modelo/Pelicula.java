package com.fotoexpress.modelo;

import com.fotoexpress.enumeraciones.FormatoPelicula;
import com.fotoexpress.enumeraciones.SensibilidadISO;

import java.util.Objects;

/**
 * Representa una película fotográfica analógica.
 * Posee marca, nombre, sensibilidad ISO y formato.
 */
public class Pelicula {
    private Marca marca;
    private String nombre;
    private SensibilidadISO sensibilidadISO;
    private FormatoPelicula formato;

    public Pelicula(Marca marca, String nombre, SensibilidadISO sensibilidadISO, FormatoPelicula formato) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la película no puede estar vacío.");
        }
        if (marca == null) {
            throw new IllegalArgumentException("La marca de la película no puede ser nula.");
        }
        if (sensibilidadISO == null) {
            throw new IllegalArgumentException("La sensibilidad ISO no puede ser nula.");
        }
        if (formato == null) {
            throw new IllegalArgumentException("El formato de la película no puede ser nulo.");
        }
        this.marca = marca;
        this.nombre = nombre.trim();
        this.sensibilidadISO = sensibilidadISO;
        this.formato = formato;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        if (marca == null) {
            throw new IllegalArgumentException("La marca no puede ser nula.");
        }
        this.marca = marca;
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

    public SensibilidadISO getSensibilidadISO() {
        return sensibilidadISO;
    }

    public void setSensibilidadISO(SensibilidadISO sensibilidadISO) {
        if (sensibilidadISO == null) {
            throw new IllegalArgumentException("La sensibilidad ISO no puede ser nula.");
        }
        this.sensibilidadISO = sensibilidadISO;
    }

    public FormatoPelicula getFormato() {
        return formato;
    }

    public void setFormato(FormatoPelicula formato) {
        if (formato == null) {
            throw new IllegalArgumentException("El formato no puede ser nulo.");
        }
        this.formato = formato;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pelicula other)) return false;
        return Objects.equals(nombre.toLowerCase(), other.nombre.toLowerCase()) &&
               Objects.equals(marca.getNombre().toLowerCase(), other.marca.getNombre().toLowerCase()) &&
               sensibilidadISO == other.sensibilidadISO &&
               formato == other.formato;
    }

    @Override
    public int hashCode() {
        return Objects.hash(marca.getNombre().toLowerCase(), nombre.toLowerCase(), sensibilidadISO, formato);
    }

    @Override
    public String toString() {
        return marca.getNombre() + " " + nombre + " (" + formato + ", " + sensibilidadISO + ")";
    }
}
