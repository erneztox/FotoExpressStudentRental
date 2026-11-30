package com.fotoexpress.modelo;

import com.fotoexpress.enumeraciones.EstadoAlquiler;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Representa el registro de alquiler de una cámara por parte de un estudiante.
 * Gestiona la fecha de inicio, fecha de devolución y estado del alquiler.
 */
public class Alquiler {
    public static final int DURACION_MAXIMA_DIAS = 8;

    private int id;
    private Estudiante estudiante;
    private Camara camara;
    private LocalDate fechaInicio;
    private LocalDate fechaDevolucion;
    private EstadoAlquiler estado;

    public Alquiler(int id, Estudiante estudiante, Camara camara, LocalDate fechaInicio) {
        if (estudiante == null) {
            throw new IllegalArgumentException("El estudiante no puede ser nulo.");
        }
        if (camara == null) {
            throw new IllegalArgumentException("La cámara no puede ser nula.");
        }
        if (fechaInicio == null) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser nula.");
        }
        this.id = id;
        this.estudiante = estudiante;
        this.camara = camara;
        this.fechaInicio = fechaInicio;
        this.fechaDevolucion = null;
        this.estado = EstadoAlquiler.ACTIVO;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }

    public Camara getCamara() {
        return camara;
    }

    public void setCamara(Camara camara) {
        this.camara = camara;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDate fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public EstadoAlquiler getEstado() {
        return estado;
    }

    public void setEstado(EstadoAlquiler estado) {
        this.estado = estado;
    }

    /**
     * Finaliza el alquiler registrando la fecha real de devolución.
     * @param fechaDevolucion Fecha en que se devolvió la cámara.
     */
    public void finalizar(LocalDate fechaDevolucion) {
        if (fechaDevolucion == null) {
            throw new IllegalArgumentException("La fecha de devolución no puede ser nula.");
        }
        if (fechaDevolucion.isBefore(this.fechaInicio)) {
            throw new IllegalArgumentException("La fecha de devolución no puede ser anterior a la fecha de inicio.");
        }
        this.fechaDevolucion = fechaDevolucion;
        this.estado = EstadoAlquiler.FINALIZADO;
    }

    /**
     * Calcula los días transcurridos entre la fecha de inicio y la fecha de devolución especificada.
     * Utiliza ChronoUnit.DAYS para el cálculo temporal.
     * @param fechaDestino Fecha hasta la cual calcular días.
     * @return Cantidad de días transcurridos.
     */
    public long calcularDias(LocalDate fechaDestino) {
        if (fechaDestino == null) {
            throw new IllegalArgumentException("La fecha de destino no puede ser nula.");
        }
        return ChronoUnit.DAYS.between(fechaInicio, fechaDestino);
    }

    /**
     * Calcula los días reales del alquiler (hasta la fecha de devolución si ya finalizó,
     * o hasta la fecha actual si sigue activo).
     * @return Cantidad de días transcurridos.
     */
    public long calcularDiasTranscurridos() {
        LocalDate fechaFin = (fechaDevolucion != null) ? fechaDevolucion : LocalDate.now();
        return ChronoUnit.DAYS.between(fechaInicio, fechaFin);
    }

    /**
     * Determina si la devolución en la fecha indicada supera la duración máxima permitida (8 días).
     * @param fechaDevolucion Fecha a verificar.
     * @return true si supera los 8 días, false en caso contrario.
     */
    public boolean superaDuracionMaxima(LocalDate fechaDevolucion) {
        return calcularDias(fechaDevolucion) > DURACION_MAXIMA_DIAS;
    }

    @Override
    public String toString() {
        String finStr = (fechaDevolucion != null) ? fechaDevolucion.toString() : "En curso";
        return "Alquiler #" + id + " [" + estado + "] - Estudiante: " + estudiante.getNombre() +
               " (RUT: " + estudiante.getRut() + ") | Cámara: " + camara.getModelo() +
               " | Inicio: " + fechaInicio + " | Devolución: " + finStr;
    }
}
