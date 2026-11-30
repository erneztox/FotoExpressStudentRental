package com.fotoexpress.servicio;

import com.fotoexpress.modelo.Alquiler;
import com.fotoexpress.modelo.Penalizacion;

/**
 * Encapsula el resultado de procesar una devolución de cámara.
 * Informa sobre los días de uso, si se aplicó penalización y el detalle de la misma.
 */
public class ResultadoDevolucion {
    private final Alquiler alquiler;
    private final long diasAlquiler;
    private final boolean penalizado;
    private final Penalizacion penalizacion;
    private final String mensaje;

    public ResultadoDevolucion(Alquiler alquiler, long diasAlquiler, boolean penalizado, Penalizacion penalizacion, String mensaje) {
        this.alquiler = alquiler;
        this.diasAlquiler = diasAlquiler;
        this.penalizado = penalizado;
        this.penalizacion = penalizacion;
        this.mensaje = mensaje;
    }

    public Alquiler getAlquiler() {
        return alquiler;
    }

    public long getDiasAlquiler() {
        return diasAlquiler;
    }

    public boolean isPenalizado() {
        return penalizado;
    }

    public Penalizacion getPenalizacion() {
        return penalizacion;
    }

    public String getMensaje() {
        return mensaje;
    }

    @Override
    public String toString() {
        return mensaje;
    }
}
