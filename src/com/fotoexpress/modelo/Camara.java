package com.fotoexpress.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa una cámara fotográfica analógica disponible para alquiler.
 * Contiene marca, modelo, indicador de flash, estado de disponibilidad
 * y lista de películas compatibles.
 */
public class Camara {
    private int id;
    private Marca marca;
    private String modelo;
    private boolean soporteFlash;
    private boolean disponible;
    private final List<Pelicula> peliculasCompatibles;

    public Camara(int id, Marca marca, String modelo, boolean soporteFlash) {
        if (marca == null) {
            throw new IllegalArgumentException("La marca de la cámara no puede ser nula.");
        }
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo de la cámara no puede estar vacío.");
        }
        this.id = id;
        this.marca = marca;
        this.modelo = modelo.trim();
        this.soporteFlash = soporteFlash;
        this.disponible = true;
        this.peliculasCompatibles = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public boolean isSoporteFlash() {
        return soporteFlash;
    }

    public void setSoporteFlash(boolean soporteFlash) {
        this.soporteFlash = soporteFlash;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public List<Pelicula> getPeliculasCompatibles() {
        return Collections.unmodifiableList(peliculasCompatibles);
    }

    /**
     * Agrega una película a la lista de películas compatibles con esta cámara.
     * @param pelicula Película a asociar.
     * @return true si se agregó con éxito, false si ya estaba asociada.
     */
    public boolean agregarPeliculaCompatible(Pelicula pelicula) {
        if (pelicula == null) {
            throw new IllegalArgumentException("La película a asociar no puede ser nula.");
        }
        if (!peliculasCompatibles.contains(pelicula)) {
            peliculasCompatibles.add(pelicula);
            return true;
        }
        return false;
    }

    /**
     * Verifica si una película en particular es compatible con esta cámara.
     * @param pelicula Película a consultar.
     * @return true si es compatible, false en caso contrario.
     */
    public boolean esCompatible(Pelicula pelicula) {
        return pelicula != null && peliculasCompatibles.contains(pelicula);
    }

    /**
     * Consulta la dirección de la tienda de servicio técnico asignada a la marca de la cámara.
     * Demuestra navegación de asociaciones entre objetos: Camara -> Marca -> TiendaServicioTecnico.
     * @return Dirección de la tienda o mensaje informativo.
     */
    public String getDireccionServicioTecnico() {
        if (marca != null) {
            return marca.getDireccionTienda();
        }
        return "Sin marca asignada";
    }

    @Override
    public String toString() {
        String estadoStr = disponible ? "Disponible" : "Alquilada";
        String flashStr = soporteFlash ? "Con flash" : "Sin flash";
        return "[" + id + "] " + marca.getNombre() + " " + modelo + " (" + flashStr + ") - Estado: " + estadoStr;
    }
}
