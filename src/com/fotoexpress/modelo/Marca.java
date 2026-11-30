package com.fotoexpress.modelo;

/**
 * Representa la marca de una cámara o película.
 * Cada marca tiene una tienda de servicio técnico asignada.
 */
public class Marca {
    private String nombre;
    private TiendaServicioTecnico tiendaServicioTecnico;

    public Marca(String nombre, TiendaServicioTecnico tiendaServicioTecnico) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la marca no puede estar vacío.");
        }
        this.nombre = nombre.trim();
        this.tiendaServicioTecnico = tiendaServicioTecnico;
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

    public TiendaServicioTecnico getTiendaServicioTecnico() {
        return tiendaServicioTecnico;
    }

    public void setTiendaServicioTecnico(TiendaServicioTecnico tiendaServicioTecnico) {
        this.tiendaServicioTecnico = tiendaServicioTecnico;
    }

    /**
     * Permite consultar la dirección de la tienda de servicio técnico asignada a la marca.
     * @return Dirección de la tienda o un mensaje descriptivo si no está asignada.
     */
    public String getDireccionTienda() {
        if (tiendaServicioTecnico != null) {
            return tiendaServicioTecnico.getDireccion();
        }
        return "Sin tienda técnica asignada";
    }

    @Override
    public String toString() {
        String tiendaStr = (tiendaServicioTecnico != null) ? tiendaServicioTecnico.getNombre() : "Sin asignar";
        return nombre + " [Servicio Técnico: " + tiendaStr + "]";
    }
}
