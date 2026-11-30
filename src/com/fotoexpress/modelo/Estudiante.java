package com.fotoexpress.modelo;

import java.time.LocalDate;

/**
 * Representa a un estudiante universitario que solicita alquileres de cámaras.
 * Hereda de la clase base Persona y gestiona su universidad, alquiler activo
 * y penalización vigente si corresponde.
 */
public class Estudiante extends Persona {
    private String universidad;
    private Alquiler alquilerActivo;
    private Penalizacion penalizacionVigente;

    /**
     * Constructor que inicializa los atributos heredados mediante super().
     * @param nombre Nombre completo del estudiante.
     * @param rut Rol Único Tributario (identificador único).
     * @param universidad Nombre de la universidad a la que pertenece.
     */
    public Estudiante(String nombre, String rut, String universidad) {
        super(nombre, rut);
        if (universidad == null || universidad.isBlank()) {
            throw new IllegalArgumentException("La universidad no puede estar vacía.");
        }
        this.universidad = universidad.trim();
        this.alquilerActivo = null;
        this.penalizacionVigente = null;
    }

    public String getUniversidad() {
        return universidad;
    }

    public void setUniversidad(String universidad) {
        if (universidad == null || universidad.isBlank()) {
            throw new IllegalArgumentException("La universidad no puede estar vacía.");
        }
        this.universidad = universidad.trim();
    }

    public Alquiler getAlquilerActivo() {
        return alquilerActivo;
    }

    public void setAlquilerActivo(Alquiler alquilerActivo) {
        this.alquilerActivo = alquilerActivo;
    }

    public Penalizacion getPenalizacionVigente() {
        return penalizacionVigente;
    }

    public void setPenalizacionVigente(Penalizacion penalizacionVigente) {
        this.penalizacionVigente = penalizacionVigente;
    }

    /**
     * Verifica si el estudiante posee un alquiler en curso.
     * @return true si tiene alquiler activo, false si no.
     */
    public boolean tieneAlquilerActivo() {
        return this.alquilerActivo != null;
    }

    /**
     * Verifica si el estudiante tiene una penalización activa en una fecha dada.
     * Si la penalización ya expiró respecto a la fecha consultada, se actualiza a null.
     * @param fechaConsulta Fecha en que se evalúa la vigencia.
     * @return true si la penalización sigue vigente, false si ya no está sancionado.
     */
    public boolean tienePenalizacionVigente(LocalDate fechaConsulta) {
        if (penalizacionVigente == null) {
            return false;
        }
        if (penalizacionVigente.estaVigente(fechaConsulta)) {
            return true;
        }
        // Si la fecha ya superó la fecha de término, la penalización ya expiró
        if (fechaConsulta.isAfter(penalizacionVigente.getFechaTermino())) {
            this.penalizacionVigente = null;
        }
        return false;
    }

    /**
     * Determina si el estudiante está habilitado para realizar un nuevo alquiler en la fecha dada.
     * Requiere no tener alquiler activo y no tener penalización vigente.
     * @param fechaConsulta Fecha en que se desea alquilar.
     * @return true si puede alquilar, false en caso contrario.
     */
    public boolean puedeAlquilar(LocalDate fechaConsulta) {
        return !tieneAlquilerActivo() && !tienePenalizacionVigente(fechaConsulta);
    }

    @Override
    public String toString() {
        String estadoAlquiler = tieneAlquilerActivo() ? "Con alquiler activo" : "Sin alquiler activo";
        String estadoPenalizacion = (penalizacionVigente != null) ? "PENALIZADO hasta " + penalizacionVigente.getFechaTermino() : "Habilitado";
        return super.toString() + " - Univ: " + universidad + " | " + estadoAlquiler + " | " + estadoPenalizacion;
    }
}
