package com.fotoexpress.modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Representa una sanción o penalización aplicada a un estudiante.
 * Se aplica cuando la devolución de una cámara supera el límite de 8 días,
 * inhabilitando al estudiante por un periodo de 3 meses.
 */
public class Penalizacion {
    private LocalDate fechaInicio;
    private LocalDate fechaTermino;
    private String motivo;

    public Penalizacion(LocalDate fechaInicio, LocalDate fechaTermino, String motivo) {
        if (fechaInicio == null || fechaTermino == null) {
            throw new IllegalArgumentException("Las fechas de inicio y término no pueden ser nulas.");
        }
        if (fechaTermino.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("La fecha de término no puede ser anterior a la fecha de inicio.");
        }
        this.fechaInicio = fechaInicio;
        this.fechaTermino = fechaTermino;
        this.motivo = (motivo != null && !motivo.isBlank()) ? motivo.trim() : "Incumplimiento de plazo de alquiler";
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaTermino() {
        return fechaTermino;
    }

    public void setFechaTermino(LocalDate fechaTermino) {
        this.fechaTermino = fechaTermino;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    /**
     * Verifica si la penalización sigue vigente en una fecha determinada.
     * La penalización rige desde fechaInicio hasta fechaTermino inclusive.
     * @param fecha Fecha a verificar.
     * @return true si la penalización se encuentra vigente en dicha fecha, false en caso contrario.
     */
    public boolean estaVigente(LocalDate fecha) {
        if (fecha == null) return false;
        return !fecha.isBefore(fechaInicio) && !fecha.isAfter(fechaTermino);
    }

    /**
     * Calcula los días restantes de penalización respecto a una fecha de referencia.
     * @param fecha Fecha de consulta.
     * @return Días restantes hasta el término de la sanción, o 0 si ya expiró.
     */
    public long calcularDiasRestantes(LocalDate fecha) {
        if (fecha == null || fecha.isAfter(fechaTermino)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(fecha, fechaTermino);
    }

    @Override
    public String toString() {
        return "Penalización desde " + fechaInicio + " hasta " + fechaTermino + " (Motivo: " + motivo + ")";
    }
}
